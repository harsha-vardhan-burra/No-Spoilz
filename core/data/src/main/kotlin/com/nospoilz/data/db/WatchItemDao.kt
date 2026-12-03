package com.nospoilz.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WatchItemEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WatchItemEntity): Long

    @Update
    suspend fun update(item: WatchItemEntity): Int

    @Delete
    suspend fun delete(item: WatchItemEntity): Int

    @Query("DELETE FROM watch_items WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM watch_items ORDER BY created_at DESC")
    fun getAll(): Flow<List<WatchItemEntity>>

    @Query("SELECT * FROM watch_items ORDER BY created_at DESC")
    suspend fun getAllList(): List<WatchItemEntity>

    @Query("SELECT * FROM watch_items WHERE state = 'Protecting' ORDER BY created_at DESC")
    fun getProtecting(): Flow<List<WatchItemEntity>>

    @Query("SELECT * FROM watch_items WHERE state = 'Seen' ORDER BY created_at DESC")
    fun getSeen(): Flow<List<WatchItemEntity>>

    @Query("SELECT * FROM watch_items WHERE id = :id")
    suspend fun getById(id: Long): WatchItemEntity?

    @Query("SELECT COUNT(*) FROM watch_items")
    suspend fun count(): Int

    @Query("UPDATE watch_items SET state = 'Seen', updated_at = :now WHERE id = :id")
    suspend fun markSeen(id: Long, now: Long): Int

    @Query("UPDATE watch_items SET state = 'Protecting', updated_at = :now WHERE id = :id")
    suspend fun restore(id: Long, now: Long): Int
}