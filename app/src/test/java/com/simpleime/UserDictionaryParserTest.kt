package com.simpleime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserDictionaryParserTest {
    @Test
    fun parsesUtf8TabSeparatedEntriesAndSortsByFrequency() {
        val entries = UserDictionaryParser.parse(
            "# sample\n词语\t拼音\t词频\n中国\tzhong guo\t10000\n人工智能\tren gong zhi neng\t8000\n"
        )
        assertEquals(2, entries.size)
        assertEquals("中国", entries.first().word)
        assertEquals("zhongguo", entries.first().pinyin)
        assertEquals(10000, entries.first().frequency)
    }

    @Test
    fun skipsMalformedRowsAndDeduplicatesEntries() {
        val entries = UserDictionaryParser.parse(
            "中国\tzhong guo\t10\n中国\tzhongguo\t20\n坏行\t\t9\n无效\tzhong1\t5"
        )
        assertEquals(1, entries.size)
        assertEquals(20, entries.single().frequency)
    }

    @Test
    fun parsesRimeYamlDictionaryRows() {
        val entries = UserDictionaryParser.parse(
            "---\nname: sample\n...\n中国 zhong guo 10000\n人工智能 ren gong zhi neng 8000\n"
        )
        assertEquals(2, entries.size)
        assertEquals("中国", entries.first().word)
        assertEquals("zhongguo", entries.first().pinyin)
        assertEquals(10000, entries.first().frequency)
    }


    @Test
    fun parsesYoumoCuratedLexiconRowsWithApostropheSeparatedPinyin() {
        val entries = UserDictionaryParser.parse(
            "# word\treading\tkind\tdate\tnote\n下一条\txia'yi'tiao\tword\t2026-10-04\ttwo curators\n康养\tkang'yang\tword\t2026-10-04\ttwo curators\n"
        )
        assertEquals(2, entries.size)
        assertEquals("下一条", entries.first().word)
        assertEquals("xiayitiao", entries.first().pinyin)
        assertEquals("kangyang", entries.last().pinyin)
    }

    @Test
    fun parsesYoumoWordPackAndPreservesProbabilityOrder() {
        val entries = UserDictionaryParser.parse(
            "# youmo words 1\n中国 zhong'guo -2.0\n下一条 xia'yi'tiao -3.0\n"
        )
        assertEquals(2, entries.size)
        assertEquals("中国", entries.first().word)
        assertEquals("zhongguo", entries.first().pinyin)
        assertTrue(entries.first().frequency > entries.last().frequency)
    }

    @Test
    fun acceptsUmlautAsV() {
        assertTrue(UserDictionaryParser.parse("绿\tlv\t5").single().pinyin == "lv")
    }
}
