package com.nospoilz.detection

import com.nospoilz.model.Category
import com.nospoilz.model.Decision
import com.nospoilz.model.Lexicon
import com.nospoilz.model.PostSnapshot
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.SpoilerTerm
import com.nospoilz.model.SpoilerTermCategory
import com.nospoilz.model.WatchItem

object SpoilerScorer {
    private const val BASE_THRESHOLD = 0.5f
    private const val SENSITIVITY_LIGHT_THRESHOLD = 0.7f
    private const val SENSITIVITY_BALANCED_THRESHOLD = 0.5f
    private const val SENSITIVITY_STRICT_THRESHOLD = 0.3f

    private const val TITLE_EXACT_WEIGHT = 1.0f
    private const val TITLE_FUZZY_WEIGHT = 0.8f
    private const val ALIAS_WEIGHT = 0.7f
    private const val HASHTAG_WEIGHT = 0.6f
    private const val ENTITY_WEIGHT = 0.5f
    private const val SPOILER_TERM_WEIGHT = 0.4f

    data class ScoreBreakdown(
        val titleScore: Float = 0f,
        val aliasScore: Float = 0f,
        val hashtagScore: Float = 0f,
        val entityScore: Float = 0f,
        val spoilerTermScore: Float = 0f,
        val totalScore: Float = 0f,
        val matchedTerms: List<String> = emptyList()
    )

    fun scorePost(post: PostSnapshot, watchItem: WatchItem, lexicon: Lexicon): ScoreBreakdown {
        val normalizedText = TextNormalizer.normalizeForMatching(post.allText)
        var matchedTerms = mutableListOf<String>()

        // T0: Exact title match
        val titleNormalized = TextNormalizer.normalizeForMatching(watchItem.name)
        var titleScore = 0f
        if (normalizedText.contains(titleNormalized)) {
            titleScore = TITLE_EXACT_WEIGHT
            matchedTerms.add(watchItem.name)
        } else {
            // Fuzzy title match (substring of words)
            val titleWords = titleNormalized.split(" ").filter { it.length >= 3 }
            val titleWordMatches = titleWords.count { normalizedText.contains(it) }
            if (titleWordMatches > 0 && titleWordMatches.toFloat() / titleWords.size >= 0.6) {
                titleScore = TITLE_FUZZY_WEIGHT * (titleWordMatches.toFloat() / titleWords.size)
                matchedTerms.add(watchItem.name + " (fuzzy)")
            }
        }

        // Alias matches
        var aliasScore = 0f
        for (alias in watchItem.aliases) {
            val aliasNorm = TextNormalizer.normalizeForMatching(alias)
            if (normalizedText.contains(aliasNorm)) {
                aliasScore = maxOf(aliasScore, ALIAS_WEIGHT)
                matchedTerms.add(alias)
            }
        }

        // Hashtag matches
        var hashtagScore = 0f
        for (hashtag in watchItem.hashtags) {
            val tagNorm = TextNormalizer.normalizeForMatching(hashtag)
            if (normalizedText.contains(tagNorm)) {
                hashtagScore = maxOf(hashtagScore, HASHTAG_WEIGHT)
                matchedTerms.add("#$hashtag")
            }
        }

        // Entity matches
        var entityScore = 0f
        for (entity in watchItem.entities) {
            val entityNorm = TextNormalizer.normalizeForMatching(entity)
            if (normalizedText.contains(entityNorm)) {
                entityScore = maxOf(entityScore, ENTITY_WEIGHT)
                matchedTerms.add(entity)
            }
        }

        // Spoiler lexicon scoring (T1)
        var spoilerTermScore = 0f
        if (titleScore > 0 || aliasScore > 0 || hashtagScore > 0 || entityScore > 0) {
            // Only score spoiler terms if there's some relevance to the watch item
            for (term in lexicon.spoilerTerms) {
                val termNorm = TextNormalizer.normalizeForMatching(term.term)
                if (normalizedText.contains(termNorm)) {
                    val categoryWeight = when (term.category) {
                        SpoilerTermCategory.Generic -> 1.0f
                        SpoilerTermCategory.PlotEvent -> 1.2f
                        SpoilerTermCategory.CharacterFate -> 1.3f
                        SpoilerTermCategory.LeakedContent -> 1.1f
                        SpoilerTermCategory.PostCredit -> 1.4f
                        SpoilerTermCategory.Reaction -> 0.7f
                    }
                    spoilerTermScore = maxOf(spoilerTermScore, term.weight * categoryWeight)
                    matchedTerms.add(term.term)
                }
            }
        }

        // Title fact sheets
        val factSheet = lexicon.titleFactSheets[watchItem.name]
        if (factSheet != null) {
            for (fact in factSheet.facts) {
                val factNorm = TextNormalizer.normalizeForMatching(fact)
                if (normalizedText.contains(factNorm)) {
                    spoilerTermScore = maxOf(spoilerTermScore, 0.9f)
                    matchedTerms.add("fact: $fact")
                }
            }
        }

        val totalScore = maxOf(titleScore, aliasScore, hashtagScore, entityScore) + spoilerTermScore * 0.5f
        val cappedScore = minOf(totalScore, 1.0f)

        return ScoreBreakdown(
            titleScore = titleScore,
            aliasScore = aliasScore,
            hashtagScore = hashtagScore,
            entityScore = entityScore,
            spoilerTermScore = spoilerTermScore,
            totalScore = cappedScore,
            matchedTerms = matchedTerms.distinct()
        )
    }

    fun getThreshold(sensitivity: Sensitivity): Float = when (sensitivity) {
        Sensitivity.Light -> SENSITIVITY_LIGHT_THRESHOLD
        Sensitivity.Balanced -> SENSITIVITY_BALANCED_THRESHOLD
        Sensitivity.Strict -> SENSITIVITY_STRICT_THRESHOLD
    }

    fun decide(score: Float, sensitivity: Sensitivity, hasTitleMatch: Boolean): Decision {
        val threshold = getThreshold(sensitivity)
        return when {
            score >= threshold -> Decision.Cover
            hasTitleMatch && score >= threshold * 0.7f -> Decision.Checking
            else -> Decision.Safe
        }
    }

    fun categorize(matchedTerms: List<String>, spoilerTermScore: Float): Category? {
        val categories = matchedTerms.map { term ->
            // Simple categorization based on matched terms
            val lower = term.lowercase()
            when {
                lower.contains("ending") || lower.contains("twist") || lower.contains("post-credit") -> Category.EndingOrTwist
                lower.contains("leak") || lower.contains("bootleg") -> Category.LeakedScene
                lower.contains("dies") || lower.contains("death") || lower.contains("killed") -> Category.PlotDetail
                lower.contains("actor") || lower.contains("cast") || lower.contains("character") -> Category.CastOrCharacterReveal
                else -> Category.PlotDetail
            }
        }
        return categories.firstOrNull()
    }
}