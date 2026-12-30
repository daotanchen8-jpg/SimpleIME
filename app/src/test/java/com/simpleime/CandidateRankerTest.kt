package com.simpleime

import org.junit.Assert.assertEquals
import org.junit.Test

class CandidateRankerTest {
    @Test
    fun keepsEngineOrderWhenThereIsNoLearningData() {
        val candidates = listOf("中国", "忠告", "中古")
        assertEquals(candidates, CandidateRanker.rank(candidates, emptyMap(), emptyMap()))
    }

    @Test
    fun personalFrequencyCanPromoteARegularlyChosenWord() {
        val candidates = listOf("中国", "忠告", "中古")
        val ranked = CandidateRanker.rank(candidates, mapOf("忠告" to 20), emptyMap())
        assertEquals("忠告", ranked.first())
    }

    @Test
    fun precedingContextCanPromoteTheContextuallyChosenWord() {
        val candidates = listOf("中国", "忠告")
        val ranked = CandidateRanker.rank(
            candidates,
            globalFrequency = mapOf("忠告" to 100),
            contextualFrequency = mapOf("中国" to 8)
        )
        assertEquals("中国", ranked.first())
    }

    @Test
    fun contextHistoryPrefersTwoCharactersAndFallsBackToOne() {
        assertEquals(listOf("你好", "好"), ContextHistory.keys("早上你好"))
    }

    @Test
    fun contextHistoryDoesNotCrossWhitespace() {
        assertEquals(listOf("你", "你"), ContextHistory.keys("早上好 你").distinct())
        assertEquals(emptyList<String>(), ContextHistory.keys("你好 "))
    }
}
