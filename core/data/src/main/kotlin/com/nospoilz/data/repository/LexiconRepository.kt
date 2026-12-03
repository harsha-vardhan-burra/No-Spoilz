package com.nospoilz.data.repository

import com.nospoilz.data.db.AppDatabase
import com.nospoilz.data.db.LexiconEntity
import com.nospoilz.model.Lexicon
import com.nospoilz.model.SpoilerTerm
import com.nospoilz.model.SpoilerTermCategory
import com.nospoilz.model.TitleFactSheet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

class LexiconRepository constructor(
    private val db: AppDatabase
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getLatest(): Flow<Lexicon?> {
        return db.lexiconDao().getLatest().map { entity ->
            entity?.let { entityToLexicon(it) }
        }
    }

    suspend fun getByVersion(version: Int): Lexicon? {
        return db.lexiconDao().getByVersion(version)?.let { entityToLexicon(it) }
    }

    suspend fun insert(lexicon: Lexicon) {
        db.lexiconDao().insert(entityToLexiconEntity(lexicon))
    }

    private fun entityToLexicon(entity: LexiconEntity): Lexicon {
        val spoilerTerms = json.decodeFromString<List<com.nospoilz.model.SpoilerTerm>>(entity.spoilerTerms)
        val factSheets = json.decodeFromString<Map<String, com.nospoilz.model.TitleFactSheet>>(entity.titleFactSheets)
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
            spoilerTerms = json.encodeToString(lexicon.spoilerTerms),
            titleFactSheets = json.encodeToString(lexicon.titleFactSheets)
        )
    }
}