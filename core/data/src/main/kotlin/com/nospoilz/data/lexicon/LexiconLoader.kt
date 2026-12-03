package com.nospoilz.data.lexicon

import android.content.Context
import com.nospoilz.data.repository.LexiconRepository
import com.nospoilz.model.Lexicon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class LexiconLoader constructor(
    private val context: Context,
    private val repository: LexiconRepository
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadAndPersist(): Lexicon {
        return withContext(Dispatchers.IO) {
            val inputStream = context.assets.open("lexicon/lexicon.json")
            val jsonString = inputStream.bufferedReader().readText()
            val lexicon = json.decodeFromString<Lexicon>(jsonString)
            repository.insert(lexicon)
            lexicon
        }
    }

    suspend fun loadDefaultIfEmpty(): Lexicon? {
        return withContext(Dispatchers.IO) {
            val existingFlow = repository.getLatest()
            var existing: Lexicon? = null
            existingFlow.collect { existing = it }
            if (existing != null) return@withContext existing

            val inputStream = context.assets.open("lexicon/lexicon.json")
            val jsonString = inputStream.bufferedReader().readText()
            val lexicon = json.decodeFromString<Lexicon>(jsonString)
            repository.insert(lexicon)
            lexicon
        }
    }
}