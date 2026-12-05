package com.nospoilz.detection

import com.nospoilz.model.AiResult
import com.nospoilz.model.AiRequest
import com.nospoilz.model.Category
import com.nospoilz.model.Decision
import com.nospoilz.model.DetectionContext
import com.nospoilz.model.MediaEvidence
import com.nospoilz.model.PostKey
import com.nospoilz.model.PostSnapshot
import com.nospoilz.model.ReasonCode
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.Tier
import com.nospoilz.model.Verdict
import com.nospoilz.model.WatchItem
import com.nospoilz.model.WatchItemState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface MediaAnalyzer {
    suspend fun analyze(post: PostSnapshot): MediaEvidence
}

interface AiClassifier {
    suspend fun classify(request: AiRequest): AiResult
}

// Class and evaluate() are open so tests can wrap/record without a mocking
// framework; no other behavior depends on finality here.
open class DetectionEngine(
    private val mediaAnalyzer: MediaAnalyzer,
    private val aiClassifier: AiClassifier
) {
    open suspend fun evaluate(post: PostSnapshot, ctx: DetectionContext): Verdict = withContext(Dispatchers.Default) {
        val watchItems = ctx.watchItems.filter { it.state == WatchItemState.Protecting }
        if (watchItems.isEmpty()) {
            return@withContext safeVerdict(ReasonCode.Error)
        }

        // T0: Text matching (titles, aliases, hashtags, entities)
        var bestVerdict: Verdict? = null
        var bestScore = 0f

        for (watchItem in watchItems) {
            val breakdown = SpoilerScorer.scorePost(post, watchItem, ctx.lexicon)
            val sensitivity = ctx.sensitivityOverrides[watchItem.id] ?: watchItem.sensitivity
            val hasTitleMatch = breakdown.titleScore > 0 || breakdown.aliasScore > 0 ||
                breakdown.hashtagScore > 0 || breakdown.entityScore > 0

            val decision = SpoilerScorer.decide(breakdown.totalScore, sensitivity, hasTitleMatch)
            val category = SpoilerScorer.categorize(breakdown.matchedTerms, breakdown.spoilerTermScore)

            val reasons = buildReasons(breakdown, decision)
            val tier = if (hasTitleMatch) Tier.T0_TextMatch else Tier.T1_SpoilerIntent

            val verdict = Verdict(
                watchItemId = watchItem.id,
                score = breakdown.totalScore,
                decision = decision,
                category = category,
                tier = tier,
                reasons = reasons,
                signalScores = mapOf(
                    "title" to breakdown.titleScore,
                    "alias" to breakdown.aliasScore,
                    "hashtag" to breakdown.hashtagScore,
                    "entity" to breakdown.entityScore,
                    "spoilerTerms" to breakdown.spoilerTermScore
                )
            )

            if (verdict.score > bestScore) {
                bestScore = verdict.score
                bestVerdict = verdict
            }

            // Early exit for clear T0/T1 cover decisions
            if (decision == Decision.Cover && (tier == Tier.T0_TextMatch || breakdown.spoilerTermScore > 0.8f)) {
                return@withContext verdict
            }
        }

        // If we have a clear cover decision from T0/T1, return it
        bestVerdict?.let { v ->
            if (v.decision == Decision.Cover && v.tier in setOf(Tier.T0_TextMatch, Tier.T1_SpoilerIntent)) {
                return@withContext v
            }
        }

        // T2: Media analysis (OCR, phash) - async, for suspect posts
        val suspectVerdict = bestVerdict?.takeIf { it.decision == Decision.Checking }
        if (suspectVerdict != null) {
            val mediaEvidence = mediaAnalyzer.analyze(post)
            val updatedVerdict = incorporateMediaEvidence(suspectVerdict, mediaEvidence, ctx)
            if (updatedVerdict.decision == Decision.Cover) {
                return@withContext updatedVerdict.copy(tier = Tier.T2_MediaAnalysis)
            }
            bestVerdict = updatedVerdict
        }

        // T3: AI classification - budget permitting
        val finalCandidate = bestVerdict ?: safeVerdict(ReasonCode.Error)
        if (finalCandidate.decision == Decision.Checking && ctx.aiBudget.canMakeCall()) {
            val aiRequest = AiRequest(post, watchItems)
            try {
                val aiResult = aiClassifier.classify(aiRequest)
                ctx.aiBudget.recordCall()
                return@withContext incorporateAiResult(finalCandidate, aiResult).copy(tier = Tier.T3_AIClassifier)
            } catch (e: Exception) {
                // AI failed, fall back to current verdict with ERROR reason
                return@withContext finalCandidate.copy(
                    reasons = finalCandidate.reasons + ReasonCode.Error,
                    tier = Tier.T3_AIClassifier
                )
            }
        }

        // Fail open if still checking but no budget or AI unavailable
        if (finalCandidate.decision == Decision.Checking) {
            return@withContext finalCandidate.copy(
                decision = Decision.Safe,
                reasons = finalCandidate.reasons + ReasonCode.BudgetExhausted,
                tier = Tier.T3_AIClassifier
            )
        }

        return@withContext finalCandidate
    }

    private fun buildReasons(breakdown: SpoilerScorer.ScoreBreakdown, decision: Decision): List<ReasonCode> {
        val reasons = mutableListOf<ReasonCode>()
        if (breakdown.titleScore > 0) reasons.add(ReasonCode.TitleMatch)
        if (breakdown.aliasScore > 0) reasons.add(ReasonCode.AliasMatch)
        if (breakdown.hashtagScore > 0) reasons.add(ReasonCode.HashtagMatch)
        if (breakdown.entityScore > 0) reasons.add(ReasonCode.EntityMatch)
        if (breakdown.spoilerTermScore > 0) reasons.add(ReasonCode.SpoilerLexiconHit)
        if (decision == Decision.Cover) reasons.add(ReasonCode.SpoilerIntentScore)
        return reasons
    }

    /**
     * Incorporates media evidence (OCR text, perceptual-hash matches) into a
     * suspect verdict.
     *
     * OCR text is re-scored as a synthetic post whose caption carries the
     * recognized text; [verdict.watchItemId] may be null (verdicts are not
     * always attributable to a single watch item), so the synthetic post's
     * key is derived from the content hash alone and no `!!` is used. The
     * original [post] key is not reused because media evidence applies to the
     * analyzed crop, not the on-screen post identity.
     *
     * Internal (not private) so unit tests can exercise the null-id path
     * directly; `evaluate` only ever produces attributed verdicts.
     */
    internal fun incorporateMediaEvidence(
        verdict: Verdict,
        mediaEvidence: MediaEvidence,
        ctx: DetectionContext
    ): Verdict {
        var updatedScore = verdict.score
        val updatedReasons = verdict.reasons.toMutableList()
        var updatedCategory = verdict.category

        // OCR text matching
        if (mediaEvidence.ocrText.isNotBlank()) {
            val ocrPost = PostSnapshot(
                key = PostKey(verdict.watchItemId?.toString() ?: "media", "ocr"),
                appId = "ocr",
                bounds = com.nospoilz.model.RectI(0, 0, 0, 0),
                mediaBounds = null,
                author = null,
                caption = mediaEvidence.ocrText,
                hashtags = emptyList()
            )
            for (watchItem in ctx.watchItems) {
                if (watchItem.state != WatchItemState.Protecting) continue
                val ocrBreakdown = SpoilerScorer.scorePost(ocrPost, watchItem, ctx.lexicon)
                if (ocrBreakdown.totalScore > 0.3f) {
                    updatedScore = maxOf(updatedScore, ocrBreakdown.totalScore * 0.8f + 0.2f)
                    updatedReasons.add(ReasonCode.OCRTextMatch)
                    updatedCategory = SpoilerScorer.categorize(
                        ocrBreakdown.matchedTerms,
                        ocrBreakdown.spoilerTermScore
                    ) ?: updatedCategory
                }
            }
        }

        // Perceptual hash matching
        for (match in mediaEvidence.phashMatches) {
            if (match.isMatch) {
                updatedScore = maxOf(updatedScore, 0.85f)
                updatedReasons.add(ReasonCode.PerceptualHashMatch)
                updatedCategory = Category.LeakedScene
            }
        }

        val sensitivity = ctx.watchItems.firstOrNull { it.id == verdict.watchItemId }?.sensitivity
            ?: Sensitivity.Balanced

        // Only re-decide when the analyzer actually produced evidence; an
        // inconclusive pass keeps the verdict in Checking so the next tier
        // (T3 AI) can weigh in — or fail open on an exhausted budget.
        val hasEvidence = mediaEvidence.ocrText.isNotBlank() ||
            mediaEvidence.phashMatches.any { it.isMatch }
        val decision = when {
            !hasEvidence -> verdict.decision
            updatedScore >= SpoilerScorer.getThreshold(sensitivity) -> Decision.Cover
            else -> Decision.Safe
        }

        return verdict.copy(
            score = updatedScore,
            decision = decision,
            category = updatedCategory,
            reasons = updatedReasons.distinct()
        )
    }

    private fun incorporateAiResult(verdict: Verdict, aiResult: AiResult): Verdict {
        return verdict.copy(
            watchItemId = aiResult.watchItemId,
            score = aiResult.score,
            decision = aiResult.decision,
            category = aiResult.category,
            reasons = verdict.reasons + ReasonCode.AIClassification,
            signalScores = verdict.signalScores + ("ai" to aiResult.confidence)
        )
    }

    private fun safeVerdict(reason: ReasonCode): Verdict {
        return Verdict(
            watchItemId = null,
            score = 0f,
            decision = Decision.Safe,
            category = null,
            tier = Tier.T0_TextMatch,
            reasons = listOf(reason)
        )
    }
}
