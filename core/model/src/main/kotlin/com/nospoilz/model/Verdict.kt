package com.nospoilz.model

import kotlinx.serialization.Serializable

@Serializable
data class Verdict(
    val watchItemId: Long?,
    val score: Float, // 0.0 to 1.0
    val decision: Decision,
    val category: Category?,
    val tier: Tier,
    val reasons: List<ReasonCode>,
    val signalScores: Map<String, Float> = emptyMap(),
    val evaluatedAt: Long = System.currentTimeMillis()
) {
    val isSpoiler: Boolean get() = decision == Decision.Cover
    val isChecking: Boolean get() = decision == Decision.Checking
    val isSafe: Boolean get() = decision == Decision.Safe
}

enum class Decision {
    Safe,       // No spoiler detected
    Checking,   // Some signal, waiting for heavier tier
    Cover       // Spoiler detected, show overlay
}

enum class Category {
    PlotDetail("Plot detail"),
    EndingOrTwist("Ending or twist"),
    CastOrCharacterReveal("Cast or character reveal"),
    LeakedScene("Leaked scene"),
    Discussion("Discussion");

    val displayName: String
    constructor(displayName: String) { this.displayName = displayName }
}

enum class Tier {
    T0_TextMatch,     // Exact/fuzzy title/entity match
    T1_SpoilerIntent, // Spoiler lexicon scoring
    T2_MediaAnalysis, // OCR + phash
    T3_AIClassifier   // AI classification
}

enum class ReasonCode {
    TitleMatch,
    AliasMatch,
    HashtagMatch,
    EntityMatch,
    SpoilerLexiconHit,
    SpoilerIntentScore,
    OCRTextMatch,
    PerceptualHashMatch,
    AIClassification,
    SensitivityStrict,
    SensitivityBalanced,
    SensitivityLight,
    Error,
    BudgetExhausted,
    ModelUnavailable
}