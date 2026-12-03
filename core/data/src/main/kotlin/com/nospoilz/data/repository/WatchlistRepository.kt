package com.nospoilz.data.repository

import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for the user's watchlist.
 *
 * Abstracted for testability - allows injection of fake/in-memory implementations.
 */
interface WatchlistRepository {

    /**
     * Returns a cold Flow of all watch items, ordered by created_at DESC.
     */
    fun getAll(): Flow<List<WatchItem>>

    /**
     * Returns a Flow of only protecting (unseen) items.
     */
    fun getProtecting(): Flow<List<WatchItem>>

    /**
     * Returns a Flow of only seen items.
     */
    fun getSeen(): Flow<List<WatchItem>>

    /**
     * Returns a list of all items (one-time query).
     */
    suspend fun getAllList(): List<WatchItem>

    /**
     * Returns the item with the given ID, or null if not found.
     */
    suspend fun getById(id: Long): WatchItem?

    /**
     * Inserts a new item and returns its generated ID.
     */
    suspend fun insert(item: WatchItem): Long

    /**
     * Inserts multiple items and returns their generated IDs.
     */
    suspend fun insertAll(items: List<WatchItem>): List<Long>

    /**
     * Updates an existing item.
     */
    suspend fun update(item: WatchItem)

    /**
     * Deletes the item with the given ID.
     */
    suspend fun delete(id: Long)

    /**
     * Marks the item with the given ID as seen.
     */
    suspend fun markSeen(id: Long)

    /**
     * Restores the item with the given ID to protecting state.
     */
    suspend fun restore(id: Long)

    /**
     * Returns the total count of items in the watchlist.
     */
    suspend fun count(): Int

    /**
     * Returns items filtered by sensitivity (one-time query).
     */
    suspend fun getBySensitivity(sensitivity: Sensitivity): List<WatchItem>
}