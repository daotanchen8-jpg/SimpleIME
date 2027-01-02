package com.simpleime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinyinLexiconTest {
    @Test
    fun findsCommonPhraseByNineKeyCode() {
        assertTrue(PinyinLexicon.candidates("64426").contains("你好"))
        assertTrue(PinyinLexicon.candidates("94664486").contains("中国"))
    }

    @Test
    fun composesPhraseFromSegmentedSyllables() {
        assertTrue(PinyinLexicon.candidates("9624").contains("我爱"))
    }

    @Test
    fun prioritizesExactT9PhraseForMuBiao() {
        val candidates = PinyinLexicon.candidates("682426")
        assertEquals("目标", candidates.first())
        assertTrue(candidates.contains("目标"))
    }

    @Test
    fun includesCommonEverydayPhrases() {
        assertTrue(PinyinLexicon.candidates("96636").contains("我们"))
        assertTrue(PinyinLexicon.candidates("943943").contains("谢谢"))
        val zaijianCode = PinyinLexicon.toKeypadCode("zaijian")
        assertEquals("9245426", zaijianCode)
        assertTrue(PinyinLexicon.candidates(zaijianCode).contains("再见"))
        assertTrue(PinyinLexicon.candidates("7487832").contains("输入法"))
    }


    @Test
    fun composesImportedMultiCharacterWordWithFollowingSyllable() {
        val code = PinyinLexicon.toKeypadCode("kafeiji")
        val imported = listOf(DictionaryEntry("咖啡", "kafei", 50))

        assertTrue(PinyinLexicon.candidates(code, imported).contains("咖啡机"))
        val index = PinyinLexicon.index(imported)
        assertTrue(PinyinLexicon.candidates(code, index).contains("咖啡机"))
    }

    @Test
    fun rejectsEmptyAndInvalidInput() {
        assertTrue(PinyinLexicon.candidates("").isEmpty())
        assertTrue(PinyinLexicon.candidates("640").isEmpty())
        assertTrue(PinyinLexicon.candidates("64a26").isEmpty())
        assertTrue(PinyinLexicon.candidates("10").isEmpty())
        assertTrue(PinyinLexicon.candidates("1").isEmpty())
    }

    @Test
    fun convertsBasicSimplifiedTextToTraditional() {
        assertEquals("中國", Traditional.convert("中国"))
    }
}
