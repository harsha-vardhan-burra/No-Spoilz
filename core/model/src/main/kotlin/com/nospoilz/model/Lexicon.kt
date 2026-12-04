package com.nospoilz.model

import kotlinx.serialization.Serializable

@Serializable
data class Lexicon(
    val version: Int,
    val updatedAt: Long,
    val spoilerTerms: List<SpoilerTerm>,
    val titleFactSheets: Map<String, TitleFactSheet>
) {
    val allTerms: List<String>
        get() = spoilerTerms.map { it.term } + titleFactSheets.values.flatMap { it.facts }

    companion object {
        val EMPTY = Lexicon(
            version = 0,
            updatedAt = 0L,
            spoilerTerms = emptyList(),
            titleFactSheets = emptyMap()
        )
    }
}

@Serializable
data class SpoilerTerm(
    val term: String,
    val weight: Float, // 0.0 to 1.0
    val language: String = "en", // en, hi, te (transliterated)
    val category: SpoilerTermCategory = SpoilerTermCategory.Generic
)

enum class SpoilerTermCategory {
    Generic,           // "spoiler", "ending", "twist"
    PlotEvent,         // "dies", "killed", "betrays"
    CharacterFate,     // "death", "survives", "returns"
    LeakedContent,     // "leak", "leaked", "bootleg"
    PostCredit,        // "post-credit", "mid-credit", "end credit"
    Reaction           // "shocked", "can't believe", "mind blown"
}

@Serializable
data class TitleFactSheet(
    val title: String,
    val facts: List<String>, // specific plot points, character names, etc.
    val releaseDate: Long?
)