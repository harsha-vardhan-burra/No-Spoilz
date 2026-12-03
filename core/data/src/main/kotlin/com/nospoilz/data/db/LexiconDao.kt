package com.nospoilz.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LexiconDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(lexicon: LexiconEntity)

    @Query("SELECT * FROM lexicon WHERE version = (SELECT MAX(version) FROM lexicon)")
    fun getLatest(): Flow<LexiconEntity?>

    @Query("SELECT * FROM lexicon WHERE version = (SELECT MAX(version) FROM lexicon)")
    suspend fun getLatestOnce(): LexiconEntity?

    @Query("SELECT * FROM lexicon WHERE version = :version")
    suspend fun getByVersion(version: Int): LexiconEntity?

    @Query("SELECT MAX(version) FROM lexicon")
    suspend fun getMaxVersion(): Int?
}