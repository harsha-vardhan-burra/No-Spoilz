package com.nospoilz.data.repository

import com.nospoilz.data.db.AppDatabase
import com.nospoilz.data.db.LexiconEntity
import com.nospoilz.model.Lexicon
import com.nospoilz.model.SpoilerTerm
import com.nospoilz.model.TitleFactSheet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import javax.inject.Inject
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

/**
 * Room-based implementation of [LexiconRepository].
 *
 * Serialization boundary: the spoilerTerms / titleFactSheets JSON columns are
 * (de)serialized here — unlike WatchItemEntity, LexiconEntity stores raw JSON
 * strings rather than using TypeConverters.
 */
class RoomLexiconRepository @Inject constructor(
    private val db: AppDatabase
) : LexiconRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun getLatest(): Flow<Lexicon?> {
        return db.lexiconDao().getLatest().map { entity ->
            entity?.let { entityToLexicon(it) }
        }
    }

    override suspend fun getLatestOnce(): Lexicon? {
        return db.lexiconDao().getLatestOnce()?.let { entityToLexicon(it) }
    }

    override suspend fun insert(lexicon: Lexicon) {
        db.lexiconDao().insert(entityToLexiconEntity(lexicon))
    }

    private fun entityToLexicon(entity: LexiconEntity): Lexicon {
        val spoilerTerms = json.decodeFromString(
            ListSerializer(SpoilerTerm.serializer()),
            entity.spoilerTerms
        )
        val factSheets = json.decodeFromString(
            MapSerializer(String.serializer(), TitleFactSheet.serializer()),
            entity.titleFactSheets
        )
        return Lexicon(
            version = entity.version,
            updatedAt = entity.updatedAt,
            spoilerTerms = spoilerTerms,
            titleFactSheets = factSheets
        )
    }

    private fun entityToLexiconEntity(lexicon: Lexicon): LexiconEntity {
        return LexiconEntity(
            version = lexicon.version,
            updatedAt = lexicon.updatedAt,
            spoilerTerms = json.encodeToString(
                ListSerializer(SpoilerTerm.serializer()),
                lexicon.spoilerTerms
            ),
            titleFactSheets = json.encodeToString(
                MapSerializer(String.serializer(), TitleFactSheet.serializer()),
                lexicon.titleFactSheets
            )
        )
    }
}