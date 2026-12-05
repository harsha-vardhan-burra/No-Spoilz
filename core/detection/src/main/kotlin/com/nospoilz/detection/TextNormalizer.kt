package com.nospoilz.detection

object TextNormalizer {
    fun normalize(text: String): String {
        return text
            .lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ") // Keep letters, numbers, spaces
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun normalizeForMatching(text: String): String {
        return text
            .lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\p{M}]"), "") // Keep letters, numbers, combining marks (Devanagari matras)
    }

    fun tokenize(text: String): List<String> {
        return normalize(text).split(" ").filter { it.isNotBlank() }
    }

    fun extractHashtags(text: String): List<String> {
        // Hashtag regex: # followed by letter/digit/underscore, allowing digits at start
        // Matches: #hashtag, #house_of_the_dragon, #2026spoilers, #avengers_endgame
        // Does not match: # (alone), #123 (pure digits - rejected as invalid per platform conventions)
        return Regex("#([\\p{L}\\p{N}_][\\p{L}\\p{N}_]*)").findAll(text)
            .map { it.groupValues[1].lowercase() }
            .filter { it.any { it.isLetter() } } // Reject pure-digit hashtags
            .toList()
    }

    fun extractMentions(text: String): List<String> {
        // Mention regex: @ followed by letter/digit/underscore
        // Matches: @user, @movie_leaks, @user_123, @test_user
        return Regex("@([\\p{L}\\p{N}_][\\p{L}\\p{N}_]*)").findAll(text)
            .map { it.groupValues[1].lowercase() }
            .toList()
    }
}