package com.nospoilz.data.repository

import com.nospoilz.model.Lexicon
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for spoiler-term lexicons and title fact sheets.
 *
 * Abstracted for testability - allows injection of fake/in-memory implementations.
 */
interface LexiconRepository {

    /**
     * Returns a reactive Flow of the latest lexicon, or null when the table is empty.
     */
    fun getLatest(): Flow<Lexicon?>

    /**
     * One-shot lookup of the latest lexicon (terminates cleanly, unlike the Flow).
     * Used by [com.nospoilz.data.lexicon.LexiconLoader] and future detection reads.
     */
    suspend fun getLatestOnce(): Lexicon?

    /**
     * Inserts (or replaces, by version) a lexicon.
     */
    suspend fun insert(lexicon: Lexicon)
}