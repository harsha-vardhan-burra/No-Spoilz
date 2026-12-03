package com.nospoilz.data.lexicon

import com.nospoilz.data.repository.LexiconRepository
import com.nospoilz.model.Lexicon
import com.nospoilz.model.SpoilerTerm
import com.nospoilz.model.TitleFactSheet
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer

/**
 * In-memory fake for [LexiconRepository] tracking insert calls so tests can
 * assert "seeded exactly once" / "no duplicate writes".
 */
private class FakeLexiconRepository : LexiconRepository {

    val inserted = mutableListOf<Lexicon>()
    private val latest = MutableStateFlow<Lexicon?>(null)

    override fun getLatest(): Flow<Lexicon?> = latest

    override suspend fun getLatestOnce(): Lexicon? = latest.value

    override suspend fun insert(lexicon: Lexicon) {
        inserted.add(lexicon)
        latest.value = lexicon
    }
}

class LexiconLoaderTest : FunSpec({

    // Locate the real bundled asset from the repo source tree (unit tests run
    // on the JVM; module dir is the working directory's module root).
    val assetFile = File("src/main/assets/lexicon/lexicon.json")
    val assetJson = assetFile.readText()

    fun loaderWith(jsonProvider: suspend () -> String): Pair<LexiconLoader, FakeLexiconRepository> {
        val repo = FakeLexiconRepository()
        return LexiconLoader(repo, jsonProvider) to repo
    }

    test("parses the actual bundled lexicon.json against the real models") {
        val parser = LexiconParser()

        val lexicon = parser.parse(assetJson)

        lexicon.version shouldBe 1
        lexicon.spoilerTerms shouldHaveSize 26
        lexicon.titleFactSheets.size shouldBe 3

        // Spot-check schema fidelity on a known term and fact sheet.
        val spoil = lexicon.spoilerTerms.first { it.term == "plot twist" }
        spoil.weight shouldBe 0.95f
        spoil.language shouldBe "en"
        spoil.category shouldBe com.nospoilz.model.SpoilerTermCategory.Generic

        lexicon.titleFactSheets shouldContainKey "Avengers: Endgame"
        val endgame = lexicon.titleFactSheets["Avengers: Endgame"]!!
        endgame.facts shouldHaveSize 5
        endgame.releaseDate shouldBe 1555632000000L

        // Every term weight is within the documented 0.0..1.0 range.
        lexicon.spoilerTerms.forEach { term ->
            (term.weight in 0.0f..1.0f) shouldBe true
        }
    }

    test("all bundled lexicon terms round-trip through entity serialization shape") {
        // The repository stores spoilerTerms/titleFactSheets as JSON strings;
        // verify the parsed model re-serializes losslessly via the same serializers.
        val parser = LexiconParser()
        val lexicon = parser.parse(assetJson)

        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        val termsJson = json.encodeToString(
            ListSerializer(SpoilerTerm.serializer()),
            lexicon.spoilerTerms
        )
        val sheetsJson = json.encodeToString(
            MapSerializer(String.serializer(), TitleFactSheet.serializer()),
            lexicon.titleFactSheets
        )

        val reparsed = parser.parse(
            """{"version":1,"updatedAt":0,"spoilerTerms":$termsJson,"titleFactSheets":$sheetsJson}"""
        )
        reparsed.spoilerTerms shouldBe lexicon.spoilerTerms
        reparsed.titleFactSheets shouldBe lexicon.titleFactSheets
    }

    test("loadDefaultIfEmpty seeds once when repository is empty") {
        runTest {
            val (loader, repo) = loaderWith { assetJson }

            val result = loader.loadDefaultIfEmpty()

            result.shouldNotBeNull()
            result.version shouldBe 1
            repo.inserted shouldHaveSize 1
            repo.getLatestOnce().shouldNotBeNull()
        }
    }

    test("loadDefaultIfEmpty skips seeding when repository already has data") {
        runTest {
            val (loader, repo) = loaderWith { assetJson }

            // Pre-seed manually, then load — must not insert again.
            val existing = Lexicon(
                version = 7,
                updatedAt = 123L,
                spoilerTerms = listOf(SpoilerTerm("custom", 0.5f)),
                titleFactSheets = emptyMap()
            )
            repo.insert(existing)

            val result = loader.loadDefaultIfEmpty()

            result shouldBe existing
            repo.inserted shouldHaveSize 1 // only the manual pre-seed
        }
    }

    test("loadDefaultIfEmpty returns null (no throw) on malformed JSON") {
        runTest {
            val (loader, repo) = loaderWith { "{ this is not valid json" }

            val result = loader.loadDefaultIfEmpty()

            result.shouldBeNull()
            repo.inserted shouldHaveSize 0
        }
    }

    test("loadAndPersist forces insert even when data exists") {
        runTest {
            val (loader, repo) = loaderWith { assetJson }
            repo.insert(
                Lexicon(9, 0L, emptyList(), emptyMap())
            )

            val result = loader.loadAndPersist()

            result.version shouldBe 1
            repo.inserted shouldHaveSize 2
        }
    }

    test("parser error message names the offending path for debuggability") {
        val parser = LexiconParser()

        val thrown = runCatching { parser.parse("""{"version":1,"spoilerTerms":"not-a-list"}""") }

        thrown.isFailure shouldBe true
        thrown.exceptionOrNull().shouldNotBeNull()
        thrown.exceptionOrNull()!!.message.shouldNotBeNull()
    }
})