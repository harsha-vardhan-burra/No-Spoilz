package com.nospoilz.model

import kotlinx.serialization.Serializable

@Serializable
data class PostSnapshot(
    val key: PostKey,
    val appId: String,
    val bounds: RectI,
    val mediaBounds: RectI?,
    val author: String?,
    val caption: String,
    val hashtags: List<String>,
    val extraTexts: List<String> = emptyList(), // OCR results, accessibility descriptions
    val hasVideo: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    val allText: String
        get() = (listOf(caption) + hashtags + extraTexts + (author ?: "")).joinToString(" ")

    val contentHash: String
        get() = allText.hashCode().toString() + bounds.hashCode()
}

@Serializable
data class PostKey(
    val contentHash: String,
    val appId: String
) {
    override fun toString(): String = "$appId:$contentHash"
}

@Serializable
data class RectI(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    val centerX: Int get() = left + width / 2
    val centerY: Int get() = top + height / 2

    fun contains(x: Int, y: Int): Boolean =
        x in left..right && y in top..bottom

    fun intersects(other: RectI): Boolean =
        left < other.right && right > other.left &&
        top < other.bottom && bottom > other.top
}