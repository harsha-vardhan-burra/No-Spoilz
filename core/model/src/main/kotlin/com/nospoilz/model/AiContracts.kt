package com.nospoilz.model

import kotlinx.serialization.Serializable

@Serializable
data class AiRequest(
    val post: PostSnapshot,
    val watchItems: List<WatchItem>,
    val context: String = ""
)

@Serializable
data class AiResult(
    val watchItemId: Long?,
    val score: Float,
    val decision: Decision,
    val category: Category?,
    val reasoning: String,
    val confidence: Float
)

@Serializable
data class MediaEvidence(
    val ocrText: String = "",
    val phash: String? = null,
    val phashMatches: List<PhashMatch> = emptyList(),
    val analysisDurationMs: Long = 0
)

@Serializable
data class PhashMatch(
    val watchItemId: Long,
    val distance: Int,
    val isMatch: Boolean
)

@Serializable
data class DetectionResult(
    val verdict: Verdict,
    val mediaEvidence: MediaEvidence? = null,
    val aiResult: AiResult? = null,
    val totalDurationMs: Long = 0
)