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
    /** Accepts UTF-8 TSV and Rime .dict.yaml rows after the YAML ... marker. */
    fun parse(text: String): List<DictionaryEntry> {
        val parsed = linkedMapOf<String, DictionaryEntry>()
        var inRimeData = false

        fun add(wordValue: String, pinyinValue: String, frequencyValue: String?) {
            val word = wordValue.trim()
            val pinyin = pinyinValue.trim().lowercase().replace("ü", "v").replace("'", "").replace("’", "").filterNot { it.isWhitespace() }
            if (word.isEmpty() || word.length > 32 || word.any { it.isWhitespace() || it == '\t' }) return
            if (pinyin.isEmpty() || pinyin.any { it !in 'a'..'z' }) return
            val frequency = frequencyValue?.toIntOrNull()?.coerceIn(1, 1_000_000) ?: 1
            val entry = DictionaryEntry(word, pinyin, frequency)
            val key = "${entry.word}\u0000${entry.pinyin}"
            val previous = parsed[key]
            if (previous == null || entry.frequency > previous.frequency) parsed[key] = entry
        }

        text.lineSequence().forEach { raw ->
            val line = raw.trim().removePrefix("\uFEFF")
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) return@forEach
            if (line == "...") {
                inRimeData = true
                return@forEach
            }
            if (line == "---" || line.startsWith("%YAML")) return@forEach

            if (inRimeData) {
                val columns = line.split(Regex("\\s+"))
                if (columns.size < 2) return@forEach
                val hasFrequency = columns.last().toIntOrNull() != null
                val pinyinEnd = if (hasFrequency) columns.lastIndex else columns.size
                if (pinyinEnd <= 1) return@forEach
                add(columns.first(), columns.subList(1, pinyinEnd).joinToString(""), if (hasFrequency) columns.last() else null)
            } else {
                val columns = line.split('\t')
                if (columns.size < 2) return@forEach
                val word = columns[0].trim()
                if (word == "词语" || word.equals("word", true) || word == "汉字") return@forEach
                add(word, columns[1], columns.getOrNull(2))
            }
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
