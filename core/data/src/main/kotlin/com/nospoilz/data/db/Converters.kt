package com.nospoilz.data.db

import androidx.room.TypeConverter
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItemState
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

/**
 * Room TypeConverters for :core:data.
 *
 * Single source of truth for (de)serializing non-primitive columns:
 * list fields are stored as kotlinx-serialization JSON arrays, enums by name.
 * The repository layer must not do any manual JSON encoding/decoding.
 */
class Converters {

    @TypeConverter
    fun fromStringList(value: String?): List<String> {
        // Blank/null column (fresh DB row or legacy data) -> empty list, never crash.
        if (value.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString(ListSerializer(String.serializer()), value) }
            .getOrDefault(emptyList())
    }

    @TypeConverter
    fun toStringList(list: List<String>): String {
        return json.encodeToString(ListSerializer(String.serializer()), list)
    }

    @TypeConverter
    fun fromSensitivity(value: String?): Sensitivity {
        return value?.let { runCatching { Sensitivity.valueOf(it) }.getOrNull() } ?: Sensitivity.Balanced
    }

    @TypeConverter
    fun toSensitivity(sensitivity: Sensitivity): String {
        return sensitivity.name
    }

    @TypeConverter
    fun fromWatchItemState(value: String?): WatchItemState {
        return value?.let { runCatching { WatchItemState.valueOf(it) }.getOrNull() } ?: WatchItemState.Protecting
    }

    @TypeConverter
    fun toWatchItemState(state: WatchItemState): String {
        return state.name
    }
}