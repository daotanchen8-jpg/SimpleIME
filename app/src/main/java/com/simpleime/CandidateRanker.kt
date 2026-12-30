package com.simpleime

import kotlin.math.ln

/**
 * Lightweight on-device adaptive candidate ranking. Original engine order is
 * preserved as a deterministic tie-breaker; selection counts stay on device.
 */
object CandidateRanker {
    fun rank(
        candidates: List<String>,
        globalFrequency: Map<String, Int>,
        contextualFrequency: Map<String, Int>
    ): List<String> = candidates.withIndex()
        .sortedWith(
            compareByDescending<IndexedValue<String>> { (_, word) ->
                score(globalFrequency[word] ?: 0, contextualFrequency[word] ?: 0)
            }.thenBy { it.index }
        )
        .map { it.value }

    private fun score(global: Int, contextual: Int): Double =
        1.25 * ln(1.0 + global.coerceAtLeast(0)) +
            3.0 * ln(1.0 + contextual.coerceAtLeast(0))
}

/**
 * Returns the most specific recent context first, followed by a one-character
 * fallback. Whitespace ends a context so learning does not cross word breaks.
 */
object ContextHistory {
    fun keys(beforeText: String): List<String> {
        val token = beforeText.takeLastWhile { !it.isWhitespace() }
        if (token.isEmpty()) return emptyList()
        return listOf(token.takeLast(2), token.takeLast(1)).distinct()
    }
}
