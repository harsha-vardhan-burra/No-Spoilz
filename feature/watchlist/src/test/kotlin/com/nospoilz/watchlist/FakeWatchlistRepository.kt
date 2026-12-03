package com.nospoilz.watchlist

import com.nospoilz.data.repository.WatchlistRepository
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * In-memory fake for [WatchlistRepository], mirroring Room's reactive behavior:
 * every mutation emits a new list on the shared flow.
 */
class FakeWatchlistRepository(
    seedItems: List<WatchItem> = emptyList()
) : WatchlistRepository {

    private val mutex = Mutex()
    private val nextId = MutableStateFlow(seedItems.maxOfOrNull { it.id } ?: 0L)
    private val items = MutableStateFlow(seedItems.associateBy { it.id }.toMutableMap())

    private val _all = MutableSharedFlow<List<WatchItem>>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    init {
        _all.tryEmit(items.value.values.toList())
    }

    override fun getAll(): Flow<List<WatchItem>> = _all

    override fun getProtecting(): Flow<List<WatchItem>> =
        _all.map { list -> list.filter { it.state == com.nospoilz.model.WatchItemState.Protecting } }

    override fun getSeen(): Flow<List<WatchItem>> =
        _all.map { list -> list.filter { it.state == com.nospoilz.model.WatchItemState.Seen } }

    override suspend fun getAllList(): List<WatchItem> = mutex.withLock {
        items.value.values.sortedByDescending { it.createdAt }.toList()
    }

    override suspend fun getById(id: Long): WatchItem? = mutex.withLock {
        items.value[id]
    }

    override suspend fun insert(item: WatchItem): Long = mutex.withLock {
        val id = if (item.id == 0L) nextId.value + 1 else item.id
        if (item.id == 0L) nextId.value = id
        val stored = item.copy(id = id)
        items.value[id] = stored
        _all.tryEmit(currentSnapshot())
        id
    }

    override suspend fun insertAll(items: List<WatchItem>): List<Long> =
        items.map { insert(it) }

    override suspend fun update(item: WatchItem) {
        mutex.withLock {
            items.value[item.id] = item
            _all.tryEmit(currentSnapshot())
        }
    }

    override suspend fun delete(id: Long) {
        mutex.withLock {
            items.value.remove(id)
            _all.tryEmit(currentSnapshot())
        }
    }

    override suspend fun markSeen(id: Long) {
        mutex.withLock {
            items.value[id]?.let { item ->
                items.value[id] = item.copy(
                    state = com.nospoilz.model.WatchItemState.Seen,
                    updatedAt = System.currentTimeMillis()
                )
                _all.tryEmit(currentSnapshot())
            }
        }
    }

    override suspend fun restore(id: Long) {
        mutex.withLock {
            items.value[id]?.let { item ->
                items.value[id] = item.copy(
                    state = com.nospoilz.model.WatchItemState.Protecting,
                    updatedAt = System.currentTimeMillis()
                )
                _all.tryEmit(currentSnapshot())
            }
        }
    }

    override suspend fun count(): Int = mutex.withLock {
        items.value.size
    }

    override suspend fun getBySensitivity(sensitivity: Sensitivity): List<WatchItem> =
        getAllList().filter { it.sensitivity == sensitivity }

    private fun currentSnapshot(): List<WatchItem> =
        items.value.values.sortedByDescending { it.createdAt }
}
