package com.simpleime

import android.content.Context

data class DictionaryEntry(
    val word: String,
    val pinyin: String,
    val frequency: Int = 1
) {
    val keypadCode: String
        get() = PinyinLexicon.toKeypadCode(pinyin)
}

object UserDictionaryParser {
    /** UTF-8 TSV: word<TAB>pinyin<TAB>frequency. Header and comment lines are accepted. */
    fun parse(text: String): List<DictionaryEntry> {
        val parsed = linkedMapOf<String, DictionaryEntry>()
        text.lineSequence().forEach { raw ->
            val line = raw.trim().removePrefix("\uFEFF")
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) return@forEach
            val columns = line.split('\t')
            if (columns.size < 2) return@forEach
            val word = columns[0].trim()
            val pinyin = columns[1].trim().lowercase().replace("ü", "v")
            if (word == "词语" || word.equals("word", true) || word == "汉字") return@forEach
            if (word.isEmpty() || word.length > 32 || word.any { it.isWhitespace() || it == '\t' }) return@forEach
            if (pinyin.isEmpty() || pinyin.any { !(it in 'a'..'z' || it.isWhitespace()) }) return@forEach
            val normalized = pinyin.split(Regex("\\s+")).joinToString("")
            if (normalized.isEmpty() || normalized.any { it !in 'a'..'z' }) return@forEach
            val frequency = columns.getOrNull(2)?.trim()?.toIntOrNull()?.coerceIn(1, 1_000_000) ?: 1
            val entry = DictionaryEntry(word, normalized, frequency)
            val key = "${entry.word}\u0000${entry.pinyin}"
            val previous = parsed[key]
            if (previous == null || entry.frequency > previous.frequency) parsed[key] = entry
        }
        return parsed.values.sortedByDescending { it.frequency }
    }
}

class UserDictionaryStore(context: Context) {
    private val preferences = context.getSharedPreferences("user_dictionary", Context.MODE_PRIVATE)

    fun all(): List<DictionaryEntry> = preferences.getStringSet(KEY_ENTRIES, emptySet()).orEmpty()
        .mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 3) null else DictionaryEntry(parts[0], parts[1], parts[2].toIntOrNull() ?: 1)
        }
        .sortedByDescending { it.frequency }

    fun importText(text: String): Int {
        val incoming = UserDictionaryParser.parse(text)
        if (incoming.isEmpty()) return 0
        val merged = linkedMapOf<String, DictionaryEntry>()
        (all() + incoming).forEach { entry ->
            val key = "${entry.word}\u0000${entry.pinyin}"
            val old = merged[key]
            if (old == null || entry.frequency > old.frequency) merged[key] = entry
        }
        val stored = merged.values.take(MAX_ENTRIES)
            .map { "${it.word}\t${it.pinyin}\t${it.frequency}" }.toSet()
        preferences.edit().putStringSet(KEY_ENTRIES, stored).apply()
        return incoming.size
    }

    fun clear() {
        preferences.edit().remove(KEY_ENTRIES).apply()
    }

    private companion object {
        const val KEY_ENTRIES = "entries"
        const val MAX_ENTRIES = 100_000
    }
}
