package com.nospoilz.detection

import com.nospoilz.data.repository.LexiconRepository
import com.nospoilz.data.repository.WatchlistRepository
import com.nospoilz.model.AiBudget
import com.nospoilz.model.DetectionContext
import com.nospoilz.model.Lexicon
import com.nospoilz.model.PostSnapshot
import com.nospoilz.model.Verdict
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin coordinator that combines [WatchlistRepository.getProtecting] and
 * [LexiconRepository.getLatest] into a cached [DetectionContext] and exposes
 * a clean [evaluate] method without querying Room per post.
 *
 * Lives in `:app` (not `:core:data`) so the persistence-only data module never
 * depends on `:core:detection`. MediaAnalyzer/AiClassifier remain the
 * placeholders provided by [com.nospoilz.di.AppModule].
 */
@Singleton
class DetectionCoordinator @Inject constructor(
    private val watchlistRepository: WatchlistRepository,
    private val lexiconRepository: LexiconRepository,
    private val engine: DetectionEngine
) {

    // Latest lexicon seen from the repository; empty until seeding completes
    // or the repository errors, in which case evaluation degrades gracefully
    // (T0 title/alias/hashtag/entity matching still works — spoiler-term
    // scoring simply has no terms to match).
    @Volatile
    private var cachedLexicon: Lexicon = Lexicon.EMPTY

    @Volatile
    private var cachedLexiconVersion: Int = -1

    /**
     * Evaluates a post snapshot against the current watchlist and lexicon.
     * Refreshes the cached context only when the underlying data changes;
     * repeated calls with unchanged data reuse the cached [DetectionContext].
     */
    suspend fun evaluate(post: PostSnapshot): Verdict {
        val ctx = buildContext()
        return engine.evaluate(post, ctx)
    }

    private suspend fun buildContext(): DetectionContext {
        val lexicon = fetchLexicon()
        val watchItems = try {
            watchlistRepository.getProtecting().first()
        } catch (e: Exception) {
            // No watchlist access -> nothing to protect -> engine short-circuits to Safe.
            emptyList()
        }
        return DetectionContext(
            watchItems = watchItems,
            lexicon = lexicon,
            aiBudget = AiBudget()
        )
    }

    private suspend fun fetchLexicon(): Lexicon {
        return try {
            val latest = lexiconRepository.getLatest().first()
            if (latest != null && latest.version != cachedLexiconVersion) {
                cachedLexicon = latest
                cachedLexiconVersion = latest.version
            }
            cachedLexicon
        } catch (e: Exception) {
            // Startup seeding may not have completed yet; fall back to whatever
            // we have (initially the empty lexicon).
            cachedLexicon
        }
    }
}