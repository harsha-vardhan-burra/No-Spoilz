package com.nospoilz.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItemState

/**
 * Room entity for a watched title.
 *
 * List fields (aliases, hashtags, entities) are stored as JSON arrays via
 * [Converters] — the entity holds List<String> directly, so callers never
 * touch serialized forms.
 */
@Entity(tableName = "watch_items")
data class WatchItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "aliases")
    val aliases: List<String> = emptyList(),

    @ColumnInfo(name = "hashtags")
    val hashtags: List<String> = emptyList(),

    @ColumnInfo(name = "entities")
    val entities: List<String> = emptyList(),

    @ColumnInfo(name = "release_date")
    val releaseDate: Long? = null,

    @ColumnInfo(name = "sensitivity")
    val sensitivity: Sensitivity = Sensitivity.Balanced,

    @ColumnInfo(name = "state")
    val state: WatchItemState = WatchItemState.Protecting,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)