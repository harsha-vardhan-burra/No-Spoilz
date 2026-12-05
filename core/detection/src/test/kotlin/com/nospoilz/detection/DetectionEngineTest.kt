package com.nospoilz.detection

import com.nospoilz.model.AiBudget
import com.nospoilz.model.AiRequest
import com.nospoilz.model.AiResult
import com.nospoilz.model.Category
import com.nospoilz.model.Decision
import com.nospoilz.model.DetectionContext
import com.nospoilz.model.Lexicon
import com.nospoilz.model.MediaEvidence
import com.nospoilz.model.PostKey
import com.nospoilz.model.PostSnapshot
import com.nospoilz.model.ReasonCode
import com.nospoilz.model.RectI
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.SpoilerTerm
import com.nospoilz.model.SpoilerTermCategory
import com.nospoilz.model.Tier
import com.nospoilz.model.TitleFactSheet
import com.nospoilz.model.Verdict
import com.nospoilz.model.WatchItem
import com.nospoilz.model.WatchItemState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.floats.shouldBeGreaterThan
import io.kotest.matchers.floats.shouldBeLessThanOrEqual
import io.kotest.matchers.types.shouldBeInstanceOf

private fun post(caption: String): PostSnapshot {
    return PostSnapshot(
        key = PostKey("test", "test"),
        appId = "test",
        bounds = RectI(0, 0, 100, 100),
        mediaBounds = null,
        author = "test",
        caption = caption,
        hashtags = emptyList()
    )
}

class TextNormalizerTest : FunSpec({
    test("normalize: lowercases and collapses whitespace") {
        TextNormalizer.normalize("  HELLO   WORLD  ") shouldBe "hello world"
    }

    test("normalize: strips punctuation, keeps letters/numbers/spaces") {
        TextNormalizer.normalize("Hello, World! 123") shouldBe "hello world 123"
    }

    test("normalizeForMatching: removes ALL non-alphanumeric for fuzzy matching") {
        TextNormalizer.normalizeForMatching("Hello, World!") shouldBe "helloworld"
    }

    test("normalizeForMatching: preserves Devanagari combining marks (matras)") {
        // Combining marks (\p{M}) must survive normalization or Hindi text like
        // "नमस्ते" loses its matras and no longer matches lexicon entries.
        TextNormalizer.normalizeForMatching("नमस्ते") shouldBe "नमस्ते"
    }

    test("normalizeForMatching: handles mixed scripts") {
        TextNormalizer.normalizeForMatching("Helloनमस्ते") shouldBe "helloनमस्ते"
    }

    test("tokenize: splits on whitespace") {
        TextNormalizer.tokenize("a b c") shouldBe listOf("a", "b", "c")
    }

    test("extractHashtags: extracts hashtag terms without #") {
        TextNormalizer.extractHashtags("#spoiler #ending #twist") shouldBe listOf("spoiler", "ending", "twist")
    }

    test("extractHashtags: ignores invalid hashtags") {
        // "# spoiler" has a space after #; "#123" is digit-only — real platforms
        // require hashtags to start with a letter, so both are rejected.
        TextNormalizer.extractHashtags("# spoiler #123").isEmpty() shouldBe true
    }

    test("extractHashtags: allows digits after a leading letter") {
        TextNormalizer.extractHashtags("#endgame2 #avengers") shouldBe listOf("endgame2", "avengers")
    }

    test("extractMentions: extracts mention terms without @") {
        TextNormalizer.extractMentions("@user1 @user2") shouldBe listOf("user1", "user2")
    }

    test("normalize: handles zero-width characters") {
        TextNormalizer.normalize("hello​world") shouldBe "hello world"
    }

    test("normalizeForMatching: handles obfuscated text") {
        TextNormalizer.normalizeForMatching("s p o i l e r") shouldBe "spoiler"
    }

    test("extractHashtags: handles hashtags with underscores") {
        // Hashtags like #house_of_the_dragon should preserve underscores
        TextNormalizer.extractHashtags("#house_of_the_dragon #movie_leaks") shouldBe
            listOf("house_of_the_dragon", "movie_leaks")
    }

    test("extractHashtags: handles hashtags with leading digits") {
        // Hashtags like #2026spoilers should be extracted (some platforms allow digits after #)
        // Pure digit hashtags like #1999 are typically invalid
        TextNormalizer.extractHashtags("#2026spoilers #1999") shouldBe listOf("2026spoilers")
    }

    test("extractMentions: handles mentions with underscores and digits") {
        TextNormalizer.extractMentions("@movie_leaks @user_123 @test_user") shouldBe
            listOf("movie_leaks", "user_123", "test_user")
    }
})

class TrieMatcherTest : FunSpec({
    test("empty patterns: hasAnyMatch returns false") {
        TrieMatcher().hasAnyMatch("anything") shouldBe false
    }

    test("empty patterns: findMatches returns empty") {
        TrieMatcher().findMatches("anything").isEmpty() shouldBe true
    }

    test("setPatterns with blank entries filters them out") {
        val m = TrieMatcher()
        m.setPatterns(listOf("", "valid", "  "))
        m.findMatches("this is valid") shouldContain "valid"
    }

    test("findMatches: exact match") {
        val m = TrieMatcher().apply { setPatterns(listOf("spoiler", "ending")) }
        m.findMatches("this is a spoiler") shouldContain "spoiler"
    }

    test("findMatches: overlapping matches") {
        val m = TrieMatcher().apply { setPatterns(listOf("spoiler", "spoil", "oil")) }
        m.findMatches("spoiler").toSet() shouldBe setOf("spoiler", "spoil", "oil")
    }

    test("findMatches: case/punctuation normalization") {
        val m = TrieMatcher().apply { setPatterns(listOf("spoiler")) }
        m.findMatches("SPOILER!") shouldContain "spoiler"
        m.findMatches("spoiler") shouldContain "spoiler"
    }

    test("findMatches: no match returns empty") {
        val m = TrieMatcher().apply { setPatterns(listOf("spoiler")) }
        m.findMatches("nothing here").isEmpty() shouldBe true
    }

    test("findMatchesWithPositions: returns start/end positions") {
        val m = TrieMatcher().apply { setPatterns(listOf("spoiler")) }
        // normalizeForMatching strips spaces: "this is a spoiler alert" -> "thisisaspoileralert",
        // so "spoiler" occupies [7, 13].
        val matches = m.findMatchesWithPositions("this is a spoiler alert")
        matches.isNotEmpty() shouldBe true
        matches.first().pattern shouldBe "spoiler"
        matches.first().start shouldBe 7
        matches.first().end shouldBe 13
    }

    test("hasAnyMatch: true when any pattern matches") {
        val m = TrieMatcher().apply { setPatterns(listOf("spoiler", "ending")) }
        m.hasAnyMatch("spoiler alert") shouldBe true
    }

    test("hasAnyMatch: false when no patterns match") {
        val m = TrieMatcher().apply { setPatterns(listOf("spoiler", "ending")) }
        m.hasAnyMatch("nothing to see") shouldBe false
    }
})

class SpoilerScorerTest : FunSpec({
    val lexicon = Lexicon(
        version = 1,
        updatedAt = 0L,
        spoilerTerms = listOf(
            SpoilerTerm("spoiler", 0.6f, "en", SpoilerTermCategory.Generic),
            SpoilerTerm("ending", 0.9f, "en", SpoilerTermCategory.Generic),
            SpoilerTerm("dies", 0.8f, "en", SpoilerTermCategory.CharacterFate),
            SpoilerTerm("plot twist", 0.95f, "en", SpoilerTermCategory.PlotEvent),
            SpoilerTerm("leaked", 0.7f, "en", SpoilerTermCategory.LeakedContent),
            SpoilerTerm("post-credit", 0.85f, "en", SpoilerTermCategory.PostCredit),
            SpoilerTerm("can't believe", 0.5f, "en", SpoilerTermCategory.Reaction)
        ),
        titleFactSheets = mapOf(
            "Avengers: Endgame" to TitleFactSheet(
                title = "Avengers: Endgame",
                facts = listOf("Iron Man dies", "Captain America old", "time travel"),
                releaseDate = 1555632000000L
            )
        )
    )

    val watchItem = WatchItem(
        id = 1,
        name = "Avengers: Endgame",
        aliases = listOf("Endgame", "A:E"),
        hashtags = listOf("avengersendgame", "endgame"),
        entities = listOf("Iron Man", "Captain America", "Thanos"),
        sensitivity = Sensitivity.Balanced
    )

    test("exact title match scores TITLE_EXACT_WEIGHT") {
        val b = SpoilerScorer.scorePost(post("Just saw Avengers: Endgame and loved it!"), watchItem, lexicon)
        b.titleScore shouldBe 1.0f
        b.matchedTerms shouldContain "Avengers: Endgame"
    }

    test("fuzzy title match falls back to exact when normalization removes spaces") {
        // normalizeForMatching strips spaces, so "Avengers Endgame" normalizes to
        // "avengersendgame" — identical to the normalized title. The fuzzy path
        // (split on spaces of a space-less string) can only ever match fully,
        // so the fuzzy branch is effectively exact-match-or-nothing.
        val b = SpoilerScorer.scorePost(post("Avengers Endgame was amazing"), watchItem, lexicon)
        b.titleScore shouldBe 1.0f
        b.matchedTerms shouldContain "Avengers: Endgame"
    }

    test("alias match scores ALIAS_WEIGHT") {
        val b = SpoilerScorer.scorePost(post("Just finished Endgame"), watchItem, lexicon)
        b.aliasScore shouldBe 0.7f
        b.matchedTerms shouldContain "Endgame"
    }

    test("hashtag match scores HASHTAG_WEIGHT") {
        val b = SpoilerScorer.scorePost(post("Just watched #avengersendgame"), watchItem, lexicon)
        b.hashtagScore shouldBe 0.6f
        b.matchedTerms shouldContain "#avengersendgame"
    }

    test("entity match scores ENTITY_WEIGHT") {
        val b = SpoilerScorer.scorePost(post("Iron Man is my favorite"), watchItem, lexicon)
        b.entityScore shouldBe 0.5f
        b.matchedTerms shouldContain "Iron Man"
    }

    test("spoiler term without title match is GATED (score 0)") {
        val b = SpoilerScorer.scorePost(post("This movie has a spoiler in it"), watchItem, lexicon)
        b.spoilerTermScore shouldBe 0f
    }

    test("spoiler term WITH title match scores") {
        val b = SpoilerScorer.scorePost(post("Avengers: Endgame has a huge spoiler at the end"), watchItem, lexicon)
        b.spoilerTermScore shouldBeGreaterThan 0f
        b.matchedTerms shouldContain "spoiler"
    }

    test("relevance gate: alias match enables spoiler terms") {
        val b = SpoilerScorer.scorePost(post("Endgame was full of spoilers"), watchItem, lexicon)
        b.spoilerTermScore shouldBeGreaterThan 0f
    }

    test("relevance gate: entity match enables spoiler terms") {
        val b = SpoilerScorer.scorePost(post("Iron Man dies in this movie - spoiler"), watchItem, lexicon)
        b.spoilerTermScore shouldBeGreaterThan 0f
    }

    test("relevance gate: hashtag match enables spoiler terms") {
        val b = SpoilerScorer.scorePost(post("#endgame spoiler alert"), watchItem, lexicon)
        b.spoilerTermScore shouldBeGreaterThan 0f
    }

    test("fact sheet boost scores high when facts mentioned") {
        val b = SpoilerScorer.scorePost(post("Avengers: Endgame has time travel and Iron Man dies"), watchItem, lexicon)
        // "Iron Man dies" matches BOTH a fact sheet entry (0.9) and the CharacterFate
        // lexicon term "dies" (0.8 * 1.3 = 1.04); max() keeps 1.04.
        b.spoilerTermScore shouldBe 1.04f
        b.matchedTerms.any { it.startsWith("fact:") } shouldBe true
    }

    test("total score is capped at 1.0") {
        val b = SpoilerScorer.scorePost(post("Avengers: Endgame plot twist ending spoiler leaked dies"), watchItem, lexicon)
        b.totalScore shouldBe 1.0f
    }

    test("decide: Light threshold is 0.7") {
        SpoilerScorer.decide(0.6f, Sensitivity.Light, false) shouldBe Decision.Safe
        SpoilerScorer.decide(0.7f, Sensitivity.Light, false) shouldBe Decision.Cover
    }

    test("decide: Balanced threshold is 0.5") {
        SpoilerScorer.decide(0.4f, Sensitivity.Balanced, false) shouldBe Decision.Safe
        SpoilerScorer.decide(0.5f, Sensitivity.Balanced, false) shouldBe Decision.Cover
    }

    test("decide: Strict threshold is 0.3") {
        SpoilerScorer.decide(0.2f, Sensitivity.Strict, false) shouldBe Decision.Safe
        SpoilerScorer.decide(0.3f, Sensitivity.Strict, false) shouldBe Decision.Cover
    }

    test("decide: hasTitleMatch lowers threshold to Checking") {
        SpoilerScorer.decide(0.35f, Sensitivity.Balanced, true) shouldBe Decision.Checking
        SpoilerScorer.decide(0.4f, Sensitivity.Balanced, true) shouldBe Decision.Checking
        SpoilerScorer.decide(0.5f, Sensitivity.Balanced, true) shouldBe Decision.Cover
    }

    test("categorize: ending/twist -> EndingOrTwist") {
        SpoilerScorer.categorize(listOf("ending"), 0f) shouldBe Category.EndingOrTwist
        SpoilerScorer.categorize(listOf("plot twist"), 0f) shouldBe Category.EndingOrTwist
    }

    test("categorize: leak -> LeakedScene") {
        SpoilerScorer.categorize(listOf("leaked"), 0f) shouldBe Category.LeakedScene
    }

    test("categorize: dies/death -> PlotDetail") {
        SpoilerScorer.categorize(listOf("dies"), 0f) shouldBe Category.PlotDetail
    }

    test("categorize: actor/cast/character -> CastOrCharacterReveal") {
        SpoilerScorer.categorize(listOf("actor"), 0f) shouldBe Category.CastOrCharacterReveal
    }

    test("categorize: default -> PlotDetail") {
        SpoilerScorer.categorize(listOf("spoiler"), 0f) shouldBe Category.PlotDetail
    }

    test("scorePost: title + spoiler terms capped at 1.0") {
        val b = SpoilerScorer.scorePost(post("Avengers: Endgame ending was a huge spoiler"), watchItem, lexicon)
        // titleScore = 1.0, spoilerTermScore = 0.9 ("ending")
        // total = 1.0 + 0.9 * 0.5 = 1.45 -> capped at 1.0
        b.totalScore shouldBe 1.0f
    }

    test("scorePost: no relevance -> all scores zero") {
        val b = SpoilerScorer.scorePost(post("Just a random post about weather"), watchItem, lexicon)
        b.titleScore shouldBe 0f
        b.aliasScore shouldBe 0f
        b.hashtagScore shouldBe 0f
        b.entityScore shouldBe 0f
        b.spoilerTermScore shouldBe 0f
        b.totalScore shouldBe 0f
    }

    test("getThreshold: returns correct values per sensitivity") {
        SpoilerScorer.getThreshold(Sensitivity.Light) shouldBe 0.7f
        SpoilerScorer.getThreshold(Sensitivity.Balanced) shouldBe 0.5f
        SpoilerScorer.getThreshold(Sensitivity.Strict) shouldBe 0.3f
    }
})

class DetectionEngineTest : FunSpec({
    val lexicon = Lexicon(
        version = 1,
        updatedAt = 0L,
        spoilerTerms = listOf(
            SpoilerTerm("spoiler", 0.6f, "en", SpoilerTermCategory.Generic),
            SpoilerTerm("ending", 0.9f, "en", SpoilerTermCategory.Generic),
            SpoilerTerm("dies", 0.8f, "en", SpoilerTermCategory.CharacterFate)
        ),
        titleFactSheets = emptyMap()
    )

    val protectingItem = WatchItem(
        id = 1,
        name = "Avengers: Endgame",
        aliases = listOf("Endgame"),
        hashtags = listOf("avengersendgame"),
        entities = listOf("Iron Man", "Captain America"),
        sensitivity = Sensitivity.Balanced,
        state = WatchItemState.Protecting
    )

    val seenItem = WatchItem(
        id = 2,
        name = "The Matrix",
        aliases = emptyList(),
        hashtags = emptyList(),
        entities = emptyList(),
        sensitivity = Sensitivity.Balanced,
        state = WatchItemState.Seen
    )

    val context = DetectionContext(
        watchItems = listOf(protectingItem, seenItem),
        lexicon = lexicon,
        aiBudget = AiBudget(callsPerMinute = 10, callsPerDay = 100)
    )

    val mediaAnalyzer = object : MediaAnalyzer {
        override suspend fun analyze(post: PostSnapshot): MediaEvidence = MediaEvidence()
    }

    fun engine(aiClassifier: AiClassifier = object : AiClassifier {
        override suspend fun classify(request: AiRequest): AiResult =
            AiResult(null, 0f, Decision.Safe, null, "test", 0f)
    }): DetectionEngine = DetectionEngine(mediaAnalyzer, aiClassifier)

    test("evaluate: only evaluates Protecting items, ignores Seen") {
        kotlinx.coroutines.test.runTest {
            val verdict = engine().evaluate(post("The Matrix ending was a spoiler"), context)
            // The Matrix is Seen, so it shouldn't trigger
            verdict.decision shouldBe Decision.Safe
            verdict.tier shouldBe Tier.T0_TextMatch
        }
    }

    test("evaluate: Protecting item with exact title match -> Cover") {
        kotlinx.coroutines.test.runTest {
            val verdict = engine().evaluate(post("Avengers: Endgame was amazing"), context)
            verdict.decision shouldBe Decision.Cover
            verdict.tier shouldBe Tier.T0_TextMatch
            verdict.reasons shouldContain ReasonCode.TitleMatch
        }
    }

    test("evaluate: Protecting item with alias match -> Cover") {
        kotlinx.coroutines.test.runTest {
            val verdict = engine().evaluate(post("Just finished Endgame"), context)
            verdict.decision shouldBe Decision.Cover
            verdict.reasons shouldContain ReasonCode.AliasMatch
        }
    }

    test("evaluate: Protecting item with hashtag match -> Cover") {
        kotlinx.coroutines.test.runTest {
            val verdict = engine().evaluate(post("Watching #avengersendgame now"), context)
            verdict.decision shouldBe Decision.Cover
            verdict.reasons shouldContain ReasonCode.HashtagMatch
        }
    }

    test("evaluate: Protecting item with entity match -> Cover") {
        kotlinx.coroutines.test.runTest {
            val verdict = engine().evaluate(post("Iron Man is the best character"), context)
            verdict.decision shouldBe Decision.Cover
            verdict.reasons shouldContain ReasonCode.EntityMatch
        }
    }

    test("evaluate: no protecting items -> Safe with Error reason") {
        kotlinx.coroutines.test.runTest {
            val ctx = DetectionContext(watchItems = listOf(seenItem), lexicon = lexicon)
            val verdict = engine().evaluate(post("Anything"), ctx)
            verdict.decision shouldBe Decision.Safe
            verdict.reasons shouldContain ReasonCode.Error
        }
    }

    test("evaluate: early exits on Cover decision") {
        kotlinx.coroutines.test.runTest {
            val ctx = DetectionContext(
                watchItems = listOf(
                    protectingItem,
                    WatchItem(3, "Another Movie", state = WatchItemState.Protecting)
                ),
                lexicon = lexicon
            )
            val verdict = engine().evaluate(post("Avengers: Endgame ending spoiler"), ctx)
            verdict.watchItemId shouldBe protectingItem.id
            verdict.decision shouldBe Decision.Cover
        }
    }

    test("incorporateMediaEvidence: null watchItemId handled safely") {
        kotlinx.coroutines.test.runTest {
            val verdictWithNullId = Verdict(
                watchItemId = null,
                score = 0.6f,
                decision = Decision.Checking,
                category = Category.PlotDetail,
                tier = Tier.T1_SpoilerIntent,
                reasons = listOf(ReasonCode.SpoilerLexiconHit),
                signalScores = mapOf("spoiler" to 0.6f)
            )
            val evidence = MediaEvidence(ocrText = "Avengers: Endgame ending spoiler")
            val result = engine().incorporateMediaEvidence(verdictWithNullId, evidence, context)
            result.shouldBeInstanceOf<Verdict>()
            result.watchItemId.shouldBeNull()
        }
    }

    test("evaluate: fail-open on exhausted AI budget") {
        kotlinx.coroutines.test.runTest {
            val exhaustedBudget = AiBudget(callsPerMinute = 0, callsPerDay = 0)
            val ctx = DetectionContext(
                watchItems = listOf(protectingItem),
                lexicon = lexicon,
                aiBudget = exhaustedBudget
            )
            // Entity match scores 0.5. Under Light (threshold 0.7) and hasTitleMatch
            // (entity counts), decide() yields Checking (0.5 in [0.49, 0.7)) -> T2
            // returns no evidence -> stays Checking -> T3 skipped (budget) -> fail open.
            val lightCtx = ctx.copy(
                watchItems = listOf(protectingItem.copy(sensitivity = Sensitivity.Light))
            )
            val verdict = engine().evaluate(post("Iron Man is the best character"), lightCtx)
            verdict.decision shouldBe Decision.Safe
            verdict.reasons shouldContain ReasonCode.BudgetExhausted
        }
    }

    test("evaluate: AI classifier exception -> Error reason retained") {
        kotlinx.coroutines.test.runTest {
            val throwingAi = object : AiClassifier {
                override suspend fun classify(request: AiRequest): AiResult {
                    throw RuntimeException("AI failed")
                }
            }
            val ctx = DetectionContext(
                watchItems = listOf(protectingItem),
                lexicon = lexicon,
                aiBudget = AiBudget(callsPerMinute = 10, callsPerDay = 100)
            )
            val verdict = DetectionEngine(mediaAnalyzer, throwingAi).evaluate(post("Iron Man is the best character"), ctx.copy(
                watchItems = listOf(protectingItem.copy(sensitivity = Sensitivity.Light))
            ))
            verdict.reasons shouldContain ReasonCode.Error
        }
    }

    test("evaluate: multiple protecting items picks highest score") {
        kotlinx.coroutines.test.runTest {
            val ctx = DetectionContext(
                watchItems = listOf(
                    protectingItem,
                    WatchItem(2, "Another Movie", aliases = listOf("Another"), state = WatchItemState.Protecting)
                ),
                lexicon = lexicon
            )
            val verdict = engine().evaluate(post("Avengers: Endgame ending spoiler"), ctx)
            verdict.watchItemId shouldBe protectingItem.id
            verdict.decision shouldBe Decision.Cover
        }
    }

    test("evaluate: spoiler terms only score with relevance") {
        kotlinx.coroutines.test.runTest {
            val verdict = engine().evaluate(post("This movie has a spoiler and ending"), context)
            // No relevance to protecting item -> spoiler terms gated -> Safe
            verdict.decision shouldBe Decision.Safe
        }
    }

    test("evaluate: OCR evidence on suspect verdict -> Cover with OCRTextMatch") {
        kotlinx.coroutines.test.runTest {
            val mediaAnalyzerWithOcr = object : MediaAnalyzer {
                override suspend fun analyze(post: PostSnapshot): MediaEvidence =
                    MediaEvidence(ocrText = "Avengers: Endgame ending spoiler")
            }
            // Light sensitivity: entity match 0.5 -> Checking -> T2 runs. OCR text has
            // exact title + spoiler term -> score boost -> >= Light threshold 0.7 -> Cover.
            val ctx = DetectionContext(
                watchItems = listOf(protectingItem.copy(sensitivity = Sensitivity.Light)),
                lexicon = lexicon
            )
            val verdict = DetectionEngine(mediaAnalyzerWithOcr, object : AiClassifier {
                override suspend fun classify(request: AiRequest): AiResult =
                    AiResult(null, 0f, Decision.Safe, null, "test", 0f)
            }).evaluate(post("Iron Man is the best character"), ctx)
            verdict.decision shouldBe Decision.Cover
            verdict.reasons shouldContain ReasonCode.OCRTextMatch
        }
    }

    test("evaluate: phash match -> Cover with LeakedScene category") {
        kotlinx.coroutines.test.runTest {
            val mediaAnalyzerWithPhash = object : MediaAnalyzer {
                override suspend fun analyze(post: PostSnapshot): MediaEvidence =
                    MediaEvidence(
                        phashMatches = listOf(
                            com.nospoilz.model.PhashMatch(
                                watchItemId = protectingItem.id,
                                distance = 5,
                                isMatch = true
                            )
                        )
                    )
            }
            // Light sensitivity: entity match 0.5 -> Checking -> T2 runs.
            // phash match boosts score to 0.85 >= 0.7 -> Cover.
            val ctx = DetectionContext(
                watchItems = listOf(protectingItem.copy(sensitivity = Sensitivity.Light)),
                lexicon = lexicon
            )
            val verdict = DetectionEngine(mediaAnalyzerWithPhash, object : AiClassifier {
                override suspend fun classify(request: AiRequest): AiResult =
                    AiResult(null, 0f, Decision.Safe, null, "test", 0f)
            }).evaluate(post("Iron Man is the best character"), ctx)
            verdict.decision shouldBe Decision.Cover
            verdict.category shouldBe Category.LeakedScene
            verdict.reasons shouldContain ReasonCode.PerceptualHashMatch
        }
    }

    test("evaluate: inconclusive media evidence keeps Checking then fails open") {
        kotlinx.coroutines.test.runTest {
            // MediaAnalyzer returns empty evidence; AI budget exhausted.
            // Path: entity match 0.5 under Light -> Checking -> T2 no evidence
            // (stays Checking) -> T3 skipped (budget) -> fail open to Safe.
            val ctx = DetectionContext(
                watchItems = listOf(protectingItem.copy(sensitivity = Sensitivity.Light)),
                lexicon = lexicon,
                aiBudget = AiBudget(callsPerMinute = 0, callsPerDay = 0)
            )
            val verdict = engine().evaluate(post("Iron Man is the best character"), ctx)
            verdict.decision shouldBe Decision.Safe
            verdict.reasons shouldContain ReasonCode.BudgetExhausted
            verdict.tier shouldBe Tier.T3_AIClassifier
        }
    }
})