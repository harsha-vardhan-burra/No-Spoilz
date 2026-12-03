package com.nospoilz.data.repository

import com.nospoilz.data.db.AppDatabase
import javax.inject.Inject
import com.nospoilz.data.db.WatchItemEntity
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Room-based implementation of [WatchlistRepository].
 *
 * This is the production implementation that uses Room for persistence.
 */
class RoomWatchlistRepository @Inject constructor(
    private val db: AppDatabase
) : WatchlistRepository {

    override fun getAll(): Flow<List<WatchItem>> {
        return db.watchItemDao().getAll().map { entities ->
            entities.map { entityToWatchItem(it) }
        }
    }

    override fun getProtecting(): Flow<List<WatchItem>> {
        return db.watchItemDao().getProtecting().map { entities ->
            entities.map { entityToWatchItem(it) }
        }
    }

    override fun getSeen(): Flow<List<WatchItem>> {
        return db.watchItemDao().getSeen().map { entities ->
            entities.map { entityToWatchItem(it) }
        }
    }

    override suspend fun getAllList(): List<WatchItem> {
        return db.watchItemDao().getAllList().map { entityToWatchItem(it) }
    }

    override suspend fun getById(id: Long): WatchItem? {
        return db.watchItemDao().getById(id)?.let { entityToWatchItem(it) }
    }

    override suspend fun insert(item: WatchItem): Long {
        return db.watchItemDao().insert(watchItemToEntity(item))
    }

    override suspend fun insertAll(items: List<WatchItem>): List<Long> {
        return db.watchItemDao().insertAll(items.map { watchItemToEntity(it) })
    }

    override suspend fun update(item: WatchItem) {
        db.watchItemDao().update(watchItemToEntity(item))
    }

    override suspend fun delete(id: Long) {
        db.watchItemDao().deleteById(id)
    }

    override suspend fun markSeen(id: Long) {
        db.watchItemDao().markSeen(id, System.currentTimeMillis())
    }

    override suspend fun restore(id: Long) {
        db.watchItemDao().restore(id, System.currentTimeMillis())
    }

    override suspend fun count(): Int {
        return db.watchItemDao().count()
    }

    override suspend fun getBySensitivity(sensitivity: Sensitivity): List<WatchItem> {
        // Query all items and filter in memory since Room doesn't support enum column queries well
        // with the existing entity structure. This is a temporary solution until we consider
        // adding a dedicated query for sensitivity filtering.
        return getAllList().filter { it.sensitivity == sensitivity }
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