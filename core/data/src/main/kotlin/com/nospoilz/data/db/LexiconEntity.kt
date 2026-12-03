package com.nospoilz.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "lexicon")
@Serializable
data class LexiconEntity(
    @PrimaryKey
    @ColumnInfo(name = "version")
    val version: Int,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,

    @ColumnInfo(name = "spoiler_terms")
    val spoilerTerms: String, // JSON array

    @ColumnInfo(name = "title_fact_sheets")
    val titleFactSheets: String // JSON map
)