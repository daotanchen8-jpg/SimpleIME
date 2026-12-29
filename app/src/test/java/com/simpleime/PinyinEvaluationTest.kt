package com.simpleime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Small offline acceptance set for the phrases users type most often.
 * These tests validate decoding coverage, not real-device IME interaction.
 */
class PinyinEvaluationTest {
    @Test
    fun commonEverydayPhrasesAreAvailableFromTheirT9Codes() {
        val cases = mapOf(
            "nihao" to "你好",
            "women" to "我们",
            "zhongguo" to "中国",
            "shurufa" to "输入法",
            "xiexie" to "谢谢",
            "zaijian" to "再见",
            "duibuqi" to "对不起",
            "meiguanxi" to "没关系"
        )

        cases.forEach { (pinyin, expected) ->
            val code = PinyinLexicon.toKeypadCode(pinyin)
            assertTrue("$pinyin should produce a T9 code", code.isNotEmpty())
            assertTrue(
                "$expected should be a candidate for $pinyin ($code)",
                PinyinLexicon.candidates(code).contains(expected)
            )
        }
    }

    @Test
    fun importedUserPhraseCanBeRankedBeforeBuiltInCandidates() {
        val code = PinyinLexicon.toKeypadCode("nihaoma")
        val imported = listOf(DictionaryEntry("你好吗", "nihaoma", 50))

        val candidates = PinyinLexicon.candidates(code, imported)

        assertEquals("你好吗", candidates.first())
        assertEquals(candidates.size, candidates.distinct().size)
    }

    @Test
    fun invalidCharactersNeverProduceCandidates() {
        assertTrue(PinyinLexicon.candidates("12").isEmpty())
        assertTrue(PinyinLexicon.candidates("94a6").isEmpty())
    }
}
