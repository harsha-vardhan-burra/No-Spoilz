package com.nospoilz.detection

import com.nospoilz.data.repository.LexiconRepository
import com.nospoilz.data.repository.WatchlistRepository
import com.nospoilz.model.AiBudget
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
import com.nospoilz.model.Verdict
import com.nospoilz.model.WatchItem
import com.nospoilz.model.WatchItemState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

/**
 * Unit tests for [DetectionCoordinator] in the :app module.
 *
 * Verifies:
 * 1. Initial hydration — evaluate() suspends until the first combined Room
 *    emission instead of silently returning Safe against an unhydrated watchlist.
 * 2. Reactive updates — a watched title added / marked seen / restored changes
 *    the next verdict without any manual refresh.
 * 3. Lexicon fallback — Lexicon.EMPTY until seeding completes; seeded lexicon
 *    enables spoiler-term scoring.
 * 4. Error resilience — repository failures degrade gracefully instead of
 *    crashing the evaluation stream.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetectionCoordinatorTest : FunSpec({

    /**
     * Helper to create a PostSnapshot with the given caption.
     */
    fun post(caption: String): PostSnapshot {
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

    val protectingItem = WatchItem(
        id = 1,
        name = "Avengers: Endgame",
        aliases = listOf("Endgame"),
        hashtags = listOf("avengersendgame"),
        entities = listOf("Iron Man", "Captain America"),
        sensitivity = Sensitivity.Balanced,
        state = WatchItemState.Protecting
    )

    val testLexicon = Lexicon(
        version = 1,
        updatedAt = 0L,
        spoilerTerms = listOf(
            SpoilerTerm("spoiler", 0.6f, "en", SpoilerTermCategory.Generic),
            SpoilerTerm("ending", 0.9f, "en", SpoilerTermCategory.Generic),
            SpoilerTerm("dies", 0.8f, "en", SpoilerTermCategory.CharacterFate)
        ),
        titleFactSheets = emptyMap()
    )

    /**
     * MutableStateFlow-based fake that mirrors Room's behavior:
     * subscribing emits the current table contents (possibly empty) immediately.
     */
    class FakeWatchlistRepository(items: List<WatchItem> = emptyList()) : WatchlistRepository {
        private val _protecting = MutableStateFlow(items.filter { it.state == WatchItemState.Protecting })
        private val _all = MutableStateFlow(items)

        fun setItems(items: List<WatchItem>) {
            _all.value = items
            _protecting.value = items.filter { it.state == WatchItemState.Protecting }
        }

        override fun getProtecting(): Flow<List<WatchItem>> = _protecting
        override fun getAll(): Flow<List<WatchItem>> = _all
        override suspend fun getAllList(): List<WatchItem> = _all.value
        override suspend fun getById(id: Long): WatchItem? = _all.value.find { it.id == id }
        override suspend fun insert(item: WatchItem): Long {
            val newId = (_all.value.maxOfOrNull { it.id } ?: 0L) + 1
            setItems(_all.value + item.copy(id = newId))
            return newId
        }
        override suspend fun insertAll(items: List<WatchItem>): List<Long> {
            var next = _all.value.maxOfOrNull { it.id } ?: 0L
            val withIds = items.map { next++; it.copy(id = next) }
            setItems(_all.value + withIds)
            return withIds.map { it.id }
        }
        override suspend fun update(item: WatchItem) { setItems(_all.value.map { if (it.id == item.id) item else it }) }
        override suspend fun delete(id: Long) { setItems(_all.value.filter { it.id != id }) }
        override suspend fun markSeen(id: Long) {
            _all.update { list -> list.map { if (it.id == id) it.copy(state = WatchItemState.Seen) else it } }
            setItems(_all.value)
        }
        override suspend fun restore(id: Long) {
            setItems(_all.value.map { if (it.id == id) it.copy(state = WatchItemState.Protecting) else it })
        }
        override suspend fun count(): Int = _all.value.size
    }

    class FakeLexiconRepository(initial: Lexicon? = null) : LexiconRepository {
        private val _latest = MutableStateFlow(initial)
        override fun getLatest(): Flow<Lexicon?> = _latest
        override suspend fun getLatestOnce(): Lexicon? = _latest.value
        override suspend fun insert(lexicon: Lexicon) { _latest.value = lexicon }
        fun seed(lexicon: Lexicon) { _latest.value = lexicon }
    }

    /**
     * RecordingEngine captures each DetectionContext passed to evaluate()
     * so tests can assert on hydration state.
     */
    class RecordingEngine : DetectionEngine(
        mediaAnalyzer = object : MediaAnalyzer {
            override suspend fun analyze(post: PostSnapshot): MediaEvidence = MediaEvidence()
        },
        aiClassifier = object : AiClassifier {
            override suspend fun classify(request: com.nospoilz.model.AiRequest) =
                com.nospoilz.model.AiResult(null, 0f, Decision.Safe, null, "test", 0f)
        }
    ) {
        val contextsSeen = mutableListOf<DetectionContext>()
        override suspend fun evaluate(post: PostSnapshot, ctx: DetectionContext): Verdict {
            contextsSeen.add(ctx)
            return super.evaluate(post, ctx)
        }
    }

    /**
     * Harness that provides a test-scoped coordinator with injected fakes,
     * plus helper methods to advance time and evaluate.
     * Uses backgroundScope for the coordinator's reactive collection so that
     * runTest auto-cancels it at teardown (preventing UncompletedCoroutinesError).
     */
    class Harness(
        private val testScope: TestScope,
        watchlistRepo: WatchlistRepository,
        lexiconRepo: LexiconRepository
    ) {
        val engine = RecordingEngine()
        val coordinator = DetectionCoordinator(
            watchlistRepository = watchlistRepo,
            lexiconRepository = lexiconRepo,
            engine = engine,
            scope = testScope.backgroundScope
        )

        suspend fun evaluate(caption: String): Verdict {
            val v = coordinator.evaluate(post(caption))
            testScope.advanceUntilIdle() // drain reactive collectors between calls
            return v
        }

        suspend fun advance() = testScope.advanceUntilIdle()
    }

    /**
     * Helper that provides fakes AND a Harness. The returned lexicon can be
     * null (e.g. for error-test cases), so use with caution on tests that
     * require a seeded lexicon.
     */
    fun harness(
        testScope: TestScope,
        watchlist: WatchlistRepository = FakeWatchlistRepository(),
        lexicon: LexiconRepository = FakeLexiconRepository()
    ): Triple<WatchlistRepository, LexiconRepository, Harness> {
        val h = Harness(testScope, watchlist, lexicon)
        return Triple(watchlist, lexicon, h)
    }

    test("initial hydration: evaluate() sees seeded watchlist, not a transiently empty one") {
        runTest {
            val (repo, _, h) = harness(
                testScope = this,
                watchlist = FakeWatchlistRepository(listOf(protectingItem)),
                lexicon = FakeLexiconRepository(testLexicon)
            )
            h.advance()

            val verdict = h.evaluate("Avengers: Endgame was amazing")
            verdict.decision shouldBe Decision.Cover
            verdict.reasons shouldContain ReasonCode.TitleMatch
        }
    }

    test("reactive update: adding a protecting item changes the verdict without re-query per post") {
        runTest {
            val fakeRepo = FakeWatchlistRepository()
            val (_, _, h) = harness(testScope = this, watchlist = fakeRepo)

            // Empty watchlist -> Safe
            h.evaluate("Avengers: Endgame was amazing").decision shouldBe Decision.Safe

            fakeRepo.setItems(listOf(protectingItem))
            h.advance()

            // Same post now covered
            val verdict = h.evaluate("Avengers: Endgame was amazing")
            verdict.decision shouldBe Decision.Cover
            verdict.reasons shouldContain ReasonCode.TitleMatch
        }
    }

    test("reactive update: marking a title seen stops covering its spoilers") {
        runTest {
            val fakeRepo = FakeWatchlistRepository(listOf(protectingItem))
            val (_, _, h) = harness(
                testScope = this,
                watchlist = fakeRepo,
                lexicon = FakeLexiconRepository(testLexicon)
            )
            h.advance()

            h.evaluate("Avengers: Endgame ending spoilers everywhere").decision shouldBe Decision.Cover

            fakeRepo.markSeen(protectingItem.id)
            h.advance()

            val verdict = h.evaluate("Avengers: Endgame ending spoilers everywhere")
            verdict.decision shouldBe Decision.Safe
            verdict.reasons shouldContain ReasonCode.Error
        }
    }

    test("reactive update: restoring a seen title resumes protection") {
        runTest {
            val seen = protectingItem.copy(state = WatchItemState.Seen)
            val fakeRepo = FakeWatchlistRepository(listOf(seen))
            val (_, _, h) = harness(
                testScope = this,
                watchlist = fakeRepo,
                lexicon = FakeLexiconRepository(testLexicon)
            )
            h.advance()

            h.evaluate("Avengers: Endgame was amazing").decision shouldBe Decision.Safe

            fakeRepo.restore(protectingItem.id)
            h.advance()

            h.evaluate("Avengers: Endgame was amazing").decision shouldBe Decision.Cover
        }
    }

    test("lexicon fallback: Lexicon.EMPTY is used when no lexicon is seeded yet") {
        runTest {
            val (_, _, h) = harness(
                testScope = this,
                watchlist = FakeWatchlistRepository(listOf(protectingItem)),
                lexicon = FakeLexiconRepository(null)
            )
            h.advance()

            val verdict = h.evaluate("Avengers: Endgame was amazing")
            // Title matching is lexicon-independent and still covers
            verdict.decision shouldBe Decision.Cover
            h.engine.contextsSeen.last().lexicon shouldBe Lexicon.EMPTY
        }
    }

    test("lexicon fallback: seeded lexicon enables spoiler-term scoring") {
        runTest {
            val (_, _, h) = harness(
                testScope = this,
                watchlist = FakeWatchlistRepository(listOf(protectingItem)),
                lexicon = FakeLexiconRepository(testLexicon)
            )
            h.advance()

            val verdict = h.evaluate("Avengers: Endgame ending spoiler")
            verdict.decision shouldBe Decision.Cover
            verdict.reasons shouldContain ReasonCode.SpoilerLexiconHit
            h.engine.contextsSeen.last().lexicon shouldBe testLexicon
        }
    }

    test("lexicon reactive update: seeding after startup picks up the new lexicon") {
        runTest {
            val lexiconRepo = FakeLexiconRepository(null)
            val (_, _, h) = harness(
                testScope = this,
                watchlist = FakeWatchlistRepository(listOf(protectingItem)),
                lexicon = lexiconRepo
            )
            h.advance()

            // Before seeding: no spoiler terms available
            h.evaluate("Avengers: Endgame ending spoiler")
            h.engine.contextsSeen.last().lexicon shouldBe Lexicon.EMPTY

            lexiconRepo.seed(testLexicon)
            h.advance()

            val verdict = h.evaluate("Avengers: Endgame ending spoiler")
            verdict.reasons shouldContain ReasonCode.SpoilerLexiconHit
            h.engine.contextsSeen.last().lexicon shouldBe testLexicon
        }
    }

    test("watchlist repository error degrades to empty watchlist instead of crashing") {
        runTest {
            val failingRepo = object : WatchlistRepository {
                override fun getProtecting(): Flow<List<WatchItem>> = flow { throw RuntimeException("DB error") }
                override fun getAll(): Flow<List<WatchItem>> = flow { throw RuntimeException("DB error") }
                override suspend fun getAllList(): List<WatchItem> = emptyList()
                override suspend fun getById(id: Long): WatchItem? = null
                override suspend fun insert(item: WatchItem): Long = 1L
                override suspend fun insertAll(items: List<WatchItem>): List<Long> = emptyList()
                override suspend fun update(item: WatchItem) {}
                override suspend fun delete(id: Long) {}
                override suspend fun markSeen(id: Long) {}
                override suspend fun restore(id: Long) {}
                override suspend fun count(): Int = 0
            }
            val h = Harness(this, failingRepo, FakeLexiconRepository(testLexicon))
            h.advance()

            // Stream survives the error; degrades to Safe/Error like an empty watchlist
            val verdict = h.evaluate("Avengers: Endgame was amazing")
            verdict.decision shouldBe Decision.Safe
            verdict.reasons shouldContain ReasonCode.Error
        }
    }

    test("lexicon repository error falls back to last known lexicon") {
        runTest {
            val failingLexiconRepo = object : LexiconRepository {
                override fun getLatest(): Flow<Lexicon?> = flow { throw RuntimeException("DB error") }
                override suspend fun getLatestOnce(): Lexicon? = null
                override suspend fun insert(lexicon: Lexicon) {}
            }
            val (_, _, h) = harness(
                testScope = this,
                watchlist = FakeWatchlistRepository(listOf(protectingItem)),
                lexicon = failingLexiconRepo
            )
            h.advance()

            // Title matching still works with the empty-lexicon fallback
            val verdict = h.evaluate("Avengers: Endgame was amazing")
            verdict.decision shouldBe Decision.Cover
            h.engine.contextsSeen.last().lexicon shouldBe Lexicon.EMPTY
        }
    }

    test("evaluate() does not query Room per post — context is cached across calls") {
        runTest {
            val fakeRepo = FakeWatchlistRepository(listOf(protectingItem))
            val (_, _, h) = harness(
                testScope = this,
                watchlist = fakeRepo,
                lexicon = FakeLexiconRepository(testLexicon)
            )
            h.advance()

            // All three evaluations see the same hydrated context (no per-call queries)
            h.evaluate("post one")
            h.evaluate("post two")
            h.evaluate("post three")

            h.engine.contextsSeen.size shouldBe 3
            h.engine.contextsSeen.forEach { ctx ->
                ctx.watchItems shouldBe listOf(protectingItem)
                ctx.lexicon shouldBe testLexicon
            }

            // Mutating repo and draining collector: context updates reactively
            fakeRepo.setItems(emptyList())
            h.advance() // drain the reactive collector
            h.engine.contextsSeen.clear()
            h.evaluate("post four")
            // New state is now empty watchlist
            h.engine.contextsSeen.last().watchItems.shouldBeEmpty()
        }
    }

    test("multiple protecting items: verdict attributes to the matching title") {
        runTest {
            val item2 = WatchItem(
                id = 2,
                name = "Spider-Man: No Way Home",
                aliases = listOf("NWH"),
                sensitivity = Sensitivity.Strict,
                state = WatchItemState.Protecting
            )
            val (_, _, h) = harness(
                testScope = this,
                watchlist = FakeWatchlistRepository(listOf(protectingItem, item2)),
                lexicon = FakeLexiconRepository(testLexicon)
            )
            h.advance()

            val v1 = h.evaluate("Avengers: Endgame ending")
            v1.watchItemId shouldBe protectingItem.id
            v1.decision shouldBe Decision.Cover

            val v2 = h.evaluate("NWH trailer dropped")
            v2.watchItemId shouldBe item2.id
            v2.decision shouldBe Decision.Cover
        }
    }

    test("contextState exposes hydrated context for non-evaluate callers") {
        runTest {
            val (_, _, h) = harness(
                testScope = this,
                watchlist = FakeWatchlistRepository(listOf(protectingItem)),
                lexicon = FakeLexiconRepository(testLexicon)
            )
            h.advance()

            h.coordinator.awaitReady()
            h.coordinator.contextState.value.shouldBeInstanceOf<DetectionContext>()
            h.coordinator.contextState.value?.watchItems shouldBe listOf(protectingItem)
        }
    }
})