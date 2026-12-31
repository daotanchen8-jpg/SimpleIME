package com.simpleime

import org.junit.Assert.assertEquals
import org.junit.Test

class ContextHistoryAndRankingTest {
    @Test
    fun contextUsesTwoCharactersThenOneCharacterFallback() {
        assertEquals(listOf("天气", "气"), ContextHistory.keys("今天天气"))
    }

    @Test
    fun contextDoesNotCrossWhitespace() {
        assertEquals(listOf("好", "好"), ContextHistory.keys("你好 好"))
            .also { assertEquals(listOf("好"), it.distinct()) }
    }

    @Test
    fun emptyContextProducesNoKeys() {
        assertEquals(emptyList<String>(), ContextHistory.keys("   "))
    }

    @Test
    fun contextualFrequencyCanOutweighGlobalFrequency() {
        val ranked = CandidateRanker.rank(
            candidates = listOf("候选甲", "候选乙"),
            globalFrequency = mapOf("候选甲" to 100, "候选乙" to 1),
            contextualFrequency = mapOf("候选乙" to 100)
        )

        assertEquals(listOf("候选乙", "候选甲"), ranked)
    }

    @Test
    fun equalScoresPreserveEngineOrder() {
        val candidates = listOf("甲", "乙", "丙")
        assertEquals(candidates, CandidateRanker.rank(candidates, emptyMap(), emptyMap()))
    }
}
