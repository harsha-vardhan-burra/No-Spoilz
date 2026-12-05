package com.nospoilz.detection

import com.nospoilz.data.repository.LexiconRepository
import com.nospoilz.data.repository.WatchlistRepository
import com.nospoilz.model.AiBudget
import com.nospoilz.model.DetectionContext
import com.nospoilz.model.Lexicon
import com.nospoilz.model.PostSnapshot
import com.nospoilz.model.Verdict
import com.nospoilz.model.WatchItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin coordinator that combines [WatchlistRepository.getProtecting] and
 * [LexiconRepository.getLatest] into a cached [DetectionContext] and exposes
 * a clean [evaluate] method without querying Room per post.
 *
 * Hydration semantics: on the first call to [evaluate], the coordinator
 * suspends until both repository flows have emitted at least once, ensuring
 * we never silently return `Safe` against an empty watchlist that is merely
 * timing-delayed on cold start.
 *
 * After initial hydration, the context is refreshed reactively whenever
 * the watchlist or lexicon changes.
 *
 * Lives in `:app` (not `:core:data`) so the persistence-only data module never
 * depends on `:core:detection`. MediaAnalyzer/AiClassifier remain the
 * placeholders provided by [com.nospoilz.di.AppModule].
 */
@Singleton
class DetectionCoordinator @Inject constructor(
    private val watchlistRepository: WatchlistRepository,
    private val lexiconRepository: LexiconRepository,
    private val engine: DetectionEngine,
    // Process-lifetime application scope (provided by AppModule): SupervisorJob
    // so one failing collector can't cancel the other; flows are also caught
    // below. Injected so tests can drive collection on a TestDispatcher.
    private val scope: CoroutineScope
) {

    /**
     * Tracks whether initial hydration has completed.
     */
    @Volatile
    private var isHydrationComplete: Boolean = false

    /**
     * Mutex ensures only one coroutine performs the initial hydration,
     * allowing others to wait for the result.
     */
    private val hydrationMutex = Mutex()

    // Latest hydrated context, for quick access without Flow overhead.
    // Initially null; populated in ensureHydrated() or the init collector.
    @Volatile
    private var cachedContext: DetectionContext? = null

    /**
     * Exposed for tests and callers that need to observe context changes.
     * Emits null until the first hydration completes, then the latest context.
     */
    private val _contextState = MutableStateFlow<DetectionContext?>(null)
    val contextState: StateFlow<DetectionContext?> = _contextState.asStateFlow()

    init {
        // Start reactive collection of repository flows.
        // When scope is cancelled (e.g., test's backgroundScope), this collector
        // completes and the test finishes without UncompletedCoroutinesError.
        scope.launch {
            val protectingFlow = watchlistRepository.getProtecting()
                .catch { emit(emptyList()) }
            val lexiconFlow = lexiconRepository.getLatest()
                .catch { emit(null) }

            kotlinx.coroutines.flow.combine(protectingFlow, lexiconFlow) { watchItems, lexicon ->
                DetectionContext(
                    watchItems = watchItems,
                    lexicon = lexicon ?: Lexicon.EMPTY,
                    aiBudget = AiBudget()
                )
            }
                .distinctUntilChanged()
                .collect { ctx ->
                    cachedContext = ctx
                    _contextState.value = ctx
                    isHydrationComplete = true
                }
        }
    }

    /**
     * Evaluates a post snapshot against the current watchlist and lexicon.
     *
     * On cold start (before initial Room emissions complete), this method
     * suspends until both `getProtecting()` and `getLatest()` have emitted,
     * ensuring we never silently return `Safe` against an empty (not-yet-loaded)
     * watchlist.
     *
     * After hydration, subsequent calls may return immediately with cached data,
     * and will reactively update when the underlying data changes.
     */
    suspend fun evaluate(post: PostSnapshot): Verdict {
        ensureHydrated()
        val ctx = cachedContext!!
        return engine.evaluate(post, ctx)
    }

    private suspend fun ensureHydrated() {
        hydrationMutex.withLock {
            if (!isHydrationComplete) {
                // Synchronously build initial context to avoid coroutine leak issues
                val watchItems = try {
                    watchlistRepository.getProtecting().first()
                } catch (e: Exception) {
                    emptyList<WatchItem>()
                }
                val lexicon = try {
                    lexiconRepository.getLatest().first() ?: Lexicon.EMPTY
                } catch (e: Exception) {
                    Lexicon.EMPTY
                }
                cachedContext = DetectionContext(
                    watchItems = watchItems,
                    lexicon = lexicon,
                    aiBudget = AiBudget()
                )
                _contextState.value = cachedContext
                isHydrationComplete = true
            }
        }
    }

    /**
     * Exposes an explicit readiness/await path for callers that need to know
     * when the context is hydrated without evaluating a post (e.g. service
     * startup or tests).
     */
    suspend fun awaitReady() {
        ensureHydrated()
    }
}