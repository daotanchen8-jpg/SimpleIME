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
    fun rejectsEmptyAndInvalidInput() {
        assertTrue(PinyinLexicon.candidates("").isEmpty())
        assertTrue(PinyinLexicon.candidates("640").isEmpty())
        assertTrue(PinyinLexicon.candidates("64a26").isEmpty())
    }

    @Test
    fun convertsBasicSimplifiedTextToTraditional() {
        assertEquals("中國", Traditional.convert("中国"))
    }
}
