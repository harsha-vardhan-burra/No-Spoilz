package com.nospoilz.data.repository

import com.nospoilz.data.db.AppDatabase
import com.nospoilz.data.db.WatchItemEntity
import com.nospoilz.model.WatchItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository for the user's watchlist.
 *
 * Serialization boundary: all JSON handling for list/enum columns lives in
 * [com.nospoilz.data.db.Converters] (registered on [AppDatabase]). This class
 * performs only entity <-> domain mapping, never encoding/decoding.
 */
class WatchlistRepository constructor(
    private val db: AppDatabase
) {

    fun getAll(): Flow<List<WatchItem>> {
        return db.watchItemDao().getAll().map { entities ->
            entities.map { entityToWatchItem(it) }
        }
    }

    fun getProtecting(): Flow<List<WatchItem>> {
        return db.watchItemDao().getProtecting().map { entities ->
            entities.map { entityToWatchItem(it) }
        }
    }

    suspend fun getAllList(): List<WatchItem> {
        return db.watchItemDao().getAllList().map { entityToWatchItem(it) }
    }

    suspend fun getById(id: Long): WatchItem? {
        return db.watchItemDao().getById(id)?.let { entityToWatchItem(it) }
    }

    suspend fun insert(item: WatchItem): Long {
        return db.watchItemDao().insert(watchItemToEntity(item))
    }

    suspend fun insertAll(items: List<WatchItem>): List<Long> {
        return db.watchItemDao().insertAll(items.map { watchItemToEntity(it) })
    }

    suspend fun update(item: WatchItem) {
        db.watchItemDao().update(watchItemToEntity(item))
    }

    suspend fun delete(id: Long) {
        db.watchItemDao().deleteById(id)
    }

    suspend fun markSeen(id: Long) {
        db.watchItemDao().markSeen(id, System.currentTimeMillis())
    }

    suspend fun restore(id: Long) {
        db.watchItemDao().restore(id, System.currentTimeMillis())
    }

    suspend fun count(): Int {
        return db.watchItemDao().count()
    }

    private fun entityToWatchItem(entity: WatchItemEntity): WatchItem {
        return WatchItem(
            id = entity.id,
            name = entity.name,
            aliases = entity.aliases,
            hashtags = entity.hashtags,
            entities = entity.entities,
            releaseDate = entity.releaseDate,
            sensitivity = entity.sensitivity,
            state = entity.state,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    private fun watchItemToEntity(item: WatchItem): WatchItemEntity {
        return WatchItemEntity(
            id = item.id,
            name = item.name,
            aliases = item.aliases,
            hashtags = item.hashtags,
            entities = item.entities,
            releaseDate = item.releaseDate,
            sensitivity = item.sensitivity,
            state = item.state,
            createdAt = item.createdAt,
            updatedAt = item.updatedAt
        )
    }
}