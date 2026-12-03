package com.nospoilz.data.lexicon

import com.nospoilz.data.repository.LexiconRepository
import com.nospoilz.model.Lexicon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Functional core of lexicon loading — pure JSON parsing with no Android
 * dependencies, so it is directly unit-testable on the JVM.
 */
class LexiconParser(
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    /**
     * Parses a lexicon JSON document into a [Lexicon].
     * @throws SerializationException if the document does not match the schema.
     */
    fun parse(jsonString: String): Lexicon = json.decodeFromString(Lexicon.serializer(), jsonString)
}

/**
 * Loads the bundled default lexicon from assets and seeds it into the
 * repository exactly once (skips when any lexicon version already exists).
 *
 * Dependencies are interfaces/suspend functions, so tests can supply fakes
 * without Android Context or Room.
 */
class LexiconLoader(
    private val repository: LexiconRepository,
    private val defaultLexiconProvider: suspend () -> String
) {
    private val parser = LexiconParser()

    /**
     * Forces a load of the default lexicon into the repository, regardless of
     * existing data.
     */
    suspend fun loadAndPersist(): Lexicon = withContext(Dispatchers.IO) {
        val lexicon = parser.parse(defaultLexiconProvider())
        repository.insert(lexicon)
        lexicon
    }

    /**
     * Seeds the default lexicon only when the repository has no lexicon yet.
     * Returns the resulting latest lexicon (seeded or pre-existing), or null
     * when seeding failed.
     *
     * The empty check is a one-shot suspend lookup — it terminates cleanly
     * (an earlier version collected the Room Flow, which never completes).
     *
     * JSON parse errors propagate to the caller; callers that must not crash
     * startup wrap this in runCatching.
     */
    suspend fun loadDefaultIfEmpty(): Lexicon? = withContext(Dispatchers.IO) {
        val existing = repository.getLatestOnce()
        if (existing != null) return@withContext existing

        runCatching {
            val lexicon = parser.parse(defaultLexiconProvider())
            repository.insert(lexicon)
            lexicon
        }.getOrNull()
    }
}