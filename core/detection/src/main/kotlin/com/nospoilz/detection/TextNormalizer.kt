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
        return Regex("#(\\p{L}[\\p{L}\\p{N}]*)").findAll(text)
            .map { it.groupValues[1].lowercase() }
            .toList()
    }

    fun extractMentions(text: String): List<String> {
        return Regex("@(\\p{L}[\\p{L}\\p{N}]*)").findAll(text)
            .map { it.groupValues[1].lowercase() }
            .toList()
    }
}