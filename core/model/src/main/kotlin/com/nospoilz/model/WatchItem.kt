package com.nospoilz.model

import kotlinx.serialization.Serializable

@Serializable
data class WatchItem(
    val id: Long = 0,
    val name: String,
    val aliases: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val entities: List<String> = emptyList(), // characters, actors, places
    val releaseDate: Long? = null, // epoch millis
    val sensitivity: Sensitivity = Sensitivity.Balanced,
    val state: WatchItemState = WatchItemState.Protecting,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun withUpdatedName(name: String) = copy(name = name, updatedAt = System.currentTimeMillis())
    fun withUpdatedAliases(aliases: List<String>) = copy(aliases = aliases, updatedAt = System.currentTimeMillis())
    fun withUpdatedHashtags(hashtags: List<String>) = copy(hashtags = hashtags, updatedAt = System.currentTimeMillis())
    fun withUpdatedEntities(entities: List<String>) = copy(entities = entities, updatedAt = System.currentTimeMillis())
    fun withUpdatedReleaseDate(releaseDate: Long?) = copy(releaseDate = releaseDate, updatedAt = System.currentTimeMillis())
    fun withUpdatedSensitivity(sensitivity: Sensitivity) = copy(sensitivity = sensitivity, updatedAt = System.currentTimeMillis())
    fun withUpdatedState(state: WatchItemState) = copy(state = state, updatedAt = System.currentTimeMillis())
    fun markSeen() = copy(state = WatchItemState.Seen, updatedAt = System.currentTimeMillis())
    fun restore() = copy(state = WatchItemState.Protecting, updatedAt = System.currentTimeMillis())

    val allTerms: List<String>
        get() = listOf(name) + aliases + hashtags + entities
}

enum class Sensitivity {
    Light, Balanced, Strict
}

enum class WatchItemState {
    Protecting, Seen
}