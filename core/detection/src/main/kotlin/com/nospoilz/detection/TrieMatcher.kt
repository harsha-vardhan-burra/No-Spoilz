package com.nospoilz.detection

class TrieNode(
    val children: MutableMap<Char, TrieNode> = mutableMapOf(),
    val outputs: MutableList<String> = mutableListOf(),
    var failure: TrieNode? = null
) {
    fun addChild(c: Char): TrieNode {
        return children.getOrPut(c) { TrieNode() }
    }

    fun getChild(c: Char): TrieNode? = children[c]
}

class AhoCorasick(private val root: TrieNode) {
    companion object {
        fun build(patterns: List<String>): AhoCorasick {
            val root = TrieNode()
            // Build trie
            for (pattern in patterns) {
                var node = root
                for (c in pattern) {
                    node = node.addChild(c)
                }
                node.outputs.add(pattern)
            }
            // Build failure links (BFS)
            val queue = java.util.ArrayDeque<TrieNode>()
            root.failure = root
            for (child in root.children.values) {
                child.failure = root
                queue.add(child)
            }
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                for (entry in current.children.entries) {
                    val c = entry.key
                    val child = entry.value
                    queue.add(child)
                    var failure = current.failure!!
                    while (failure !== root && failure.getChild(c) == null) {
                        failure = failure.failure!!
                    }
                    child.failure = failure.getChild(c) ?: root
                    child.outputs.addAll(child.failure!!.outputs)
                }
            }
            return AhoCorasick(root)
        }
    }

    fun search(text: String): List<String> {
        val matches = mutableListOf<String>()
        var node = root
        for (c in text) {
            while (node !== root && node.getChild(c) == null) {
                node = node.failure!!
            }
            node = node.getChild(c) ?: root
            matches.addAll(node.outputs)
        }
        return matches.distinct()
    }

    fun searchWithPositions(text: String): List<MatchPosition> {
        val matches = mutableListOf<MatchPosition>()
        var node = root
        for (i in text.indices) {
            val c = text[i]
            while (node !== root && node.getChild(c) == null) {
                node = node.failure!!
            }
            node = node.getChild(c) ?: root
            for (pattern in node.outputs) {
                matches.add(MatchPosition(pattern, i - pattern.length + 1, i))
            }
        }
        return matches
    }
}

data class MatchPosition(
    val pattern: String,
    val start: Int,
    val end: Int
)

class TrieMatcher {
    private var ac: AhoCorasick? = null
    private var patterns: List<String> = emptyList()

    fun setPatterns(newPatterns: List<String>) {
        patterns = newPatterns.filter { it.isNotBlank() }.map { TextNormalizer.normalizeForMatching(it) }
        ac = if (patterns.isNotEmpty()) AhoCorasick.build(patterns) else null
    }

    fun findMatches(text: String): List<String> {
        val normalized = TextNormalizer.normalizeForMatching(text)
        return ac?.search(normalized) ?: emptyList()
    }

    fun findMatchesWithPositions(text: String): List<MatchPosition> {
        val normalized = TextNormalizer.normalizeForMatching(text)
        return ac?.searchWithPositions(normalized) ?: emptyList()
    }

    fun hasAnyMatch(text: String): Boolean {
        val normalized = TextNormalizer.normalizeForMatching(text)
        return ac?.search(normalized)?.isNotEmpty() ?: false
    }
}