package com.simpleime

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class SimpleImeService : InputMethodService() {
    private lateinit var candidates: LinearLayout
    private lateinit var sendButton: TextView
    private val composing = StringBuilder()
    private var traditional = false
    private var symbolMode = false
    private var numberMode = false
    private var candidateIndex = PinyinLexicon.index(emptyList())

    private fun setting(key: String, default: Int): Int =
        getSharedPreferences("ime_settings", MODE_PRIVATE).getInt(key, default)

    override fun onCreateInputView(): View {
        val dark = isDarkMode()
        val backgroundColor = if (dark) 0xFF202124.toInt() else 0xFFE9EDF3.toInt()
        val keyColor = if (dark) 0xFF35383D.toInt() else Color.WHITE
        val foregroundColor = if (dark) Color.WHITE else 0xFF202124.toInt()
        val keyHeight = setting("key_height_dp", 50)
        val keyRadius = setting("key_radius_dp", 11)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(5), dp(5), dp(5))
            setBackgroundColor(backgroundColor)
        }

        // Compact utility toolbar matching the supplied reference.
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        listOf("›", "☻", "〰", "🎙", "▾").forEachIndexed { index, label ->
            val item = TextView(this).apply {
                text = label
                textSize = if (index == 0 || index == 4) 22f else 19f
                gravity = Gravity.CENTER
                setTextColor(if (dark) 0xFFBFC5CE.toInt() else 0xFF68717D.toInt())
                setOnClickListener {
                    when (index) {
                        0 -> refresh()
                        1 -> currentInputConnection?.commitText("😊", 1)
                        2 -> refresh()
                        3 -> refresh()
                        4 -> refresh()
                    }
                }
            }
            toolbar.addView(item, LinearLayout.LayoutParams(0, dp(34), if (index == 0 || index == 4) 0.7f else 1f))
        }
        root.addView(toolbar)

        candidates = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(candidates, LinearLayout.LayoutParams(-1, dp(setting("candidate_height_dp", 42))))
        renderCandidates(foregroundColor, keyColor)

        // Main keypad: punctuation rail + 3x3 T9 keys + utility rail.
        val keypad = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val punctuationRail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        listOf("，", "。", "？", "！").forEach { punctuation ->
            val key = makeKey(punctuation, if (dark) 0xFF35383D.toInt() else 0xFFD9DDE3.toInt(), foregroundColor, keyRadius)
            punctuationRail.addView(key, LinearLayout.LayoutParams(-1, 0, 1f).apply {
                setMargins(dp(1), dp(2), dp(3), dp(2))
            })
            key.setOnClickListener { currentInputConnection?.commitText(punctuation, 1) }
        }
        keypad.addView(punctuationRail, LinearLayout.LayoutParams(0, dp(keyHeight * 3 + 18), 0.68f))

        val digitGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val rows = listOf(
            listOf("1", "2\nABC", "3\nDEF"),
            listOf("4\nGHI", "5\nJKL", "6\nMNO"),
            listOf("7\nPQRS", "8\nTUV", "9\nWXYZ")
        )
        rows.forEachIndexed { rowIndex, row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEachIndexed { columnIndex, label ->
                val key = makeKey(label, keyColor, foregroundColor, keyRadius)
                line.addView(key, keyLayoutParams(1f, keyHeight))
                key.setOnClickListener { onDigitKey(rowIndex, columnIndex) }
            }
            digitGrid.addView(line)
        }
        keypad.addView(digitGrid, LinearLayout.LayoutParams(0, -2, 3f))

        val utilityRail = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val utilityKeys = listOf("⌫", "重输", "0")
        utilityKeys.forEachIndexed { index, label ->
            val key = makeKey(label, if (dark) 0xFF454950.toInt() else 0xFFD9DDE3.toInt(), foregroundColor, keyRadius)
            key.textSize = if (index == 1) 15f else 24f
            utilityRail.addView(key, LinearLayout.LayoutParams(-1, dp(keyHeight), 1f).apply {
                setMargins(dp(3), dp(3), dp(1), dp(3))
            })
            key.setOnClickListener {
                when (index) {
                    0 -> onControlKey(2)
                    1 -> {
                        composing.clear()
                        symbolMode = false
                        refresh()
                    }
                    2 -> {
                        if (composing.isNotEmpty()) commitCandidate(" ")
                        else currentInputConnection?.commitText("0", 1)
                    }
                }
            }
        }
        keypad.addView(utilityRail, LinearLayout.LayoutParams(0, dp(keyHeight * 3 + 18), 0.82f))
        root.addView(keypad)

        // Bottom function row follows the reference proportions.
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        fun bottomKey(label: String, weight: Float, color: Int = keyColor, action: () -> Unit) {
            val key = makeKey(label, color, foregroundColor, keyRadius)
            bottom.addView(key, keyLayoutParams(weight, keyHeight))
            key.setOnClickListener { action() }
        }
        bottomKey("符", 0.78f) {
            symbolMode = !symbolMode
            refresh()
        }
        bottomKey(if (numberMode) "拼音" else "123", 0.78f) {
            numberMode = !numberMode
            symbolMode = false
            refresh()
        }
        bottomKey("⌄  拼音", 2.15f) {
            if (composing.isNotEmpty()) candidateWords().firstOrNull()?.let { commitCandidate(it) }
            else currentInputConnection?.commitText(" ", 1)
        }
        bottomKey("◎", 0.62f) {
            if (composing.isEmpty()) {
                traditional = !traditional
                refresh()
            } else candidateWords().firstOrNull()?.let { commitCandidate(it) }
        }
        sendButton = makeKey(sendLabel(), 0xFF3478F6.toInt(), Color.WHITE, keyRadius)
        bottom.addView(sendButton, keyLayoutParams(0.95f, keyHeight))
        sendButton.setOnClickListener { onSendKey() }
        root.addView(bottom)
        return root
    }

    private fun makeKey(label: String, color: Int, foreground: Int, radius: Int): TextView =
        TextView(this).apply {
            text = label
            textSize = setting("key_text_sp", 16).toFloat()
            gravity = Gravity.CENTER
            setTextColor(foreground)
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = dp(radius).toFloat()
            }
        }

    private fun keyLayoutParams(weight: Float, heightDp: Int) =
        LinearLayout.LayoutParams(0, dp(heightDp), weight).apply {
            setMargins(dp(3), dp(3), dp(3), dp(3))
        }

    private fun onDigitKey(row: Int, column: Int) {
        // All nine keys in the 3x3 grid are numeric T9 input.
        // Symbol mode is entered only through the dedicated bottom-row key.
        symbolMode = false
        val digit = (row * 3 + column + 1).toString()
        if (digit == "1") {
            if (composing.isEmpty()) {
                symbolMode = true
                refresh()
            }
            return
        }
        composing.append(digit)
        refresh()
    }

    private fun onControlKey(index: Int) {
        val connection = currentInputConnection ?: return
        when (index) {
            0 -> {
                if (composing.isNotEmpty()) candidateWords().firstOrNull()?.let { commitCandidate(it) }
                else { traditional = !traditional; refresh() }
            }
            1 -> {
                if (composing.isNotEmpty()) candidateWords().firstOrNull()?.let { commitCandidate(it) }
                else connection.commitText(" ", 1)
            }
            2 -> {
                if (composing.isNotEmpty()) {
                    composing.deleteCharAt(composing.length - 1)
                    refresh()
                } else connection.deleteSurroundingText(1, 0)
            }
        }
    }

    private fun onSendKey() {
        if (composing.isNotEmpty()) {
            candidateWords().firstOrNull()?.let { commitCandidate(it) }
            return
        }
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val handled = when (action) {
            EditorInfo.IME_ACTION_GO, EditorInfo.IME_ACTION_SEARCH, EditorInfo.IME_ACTION_SEND,
            EditorInfo.IME_ACTION_NEXT, EditorInfo.IME_ACTION_DONE, EditorInfo.IME_ACTION_PREVIOUS ->
                currentInputConnection?.performEditorAction(action) == true
            else -> false
        }
        if (!handled) currentInputConnection?.commitText("\n", 1)
    }

    private fun sendLabel(): String = when (currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)) {
        EditorInfo.IME_ACTION_SEARCH -> "搜索"
        EditorInfo.IME_ACTION_GO -> "前往"
        EditorInfo.IME_ACTION_SEND -> "发送"
        EditorInfo.IME_ACTION_DONE -> "完成"
        EditorInfo.IME_ACTION_NEXT -> "下一步"
        else -> "↵"
    }

    private fun refresh() {
        val dark = isDarkMode()
        renderCandidates(if (dark) Color.WHITE else 0xFF202124.toInt(), if (dark) 0xFF35383D.toInt() else Color.WHITE)
    }

    private fun renderCandidates(foreground: Int, keyColor: Int) {
        if (!::candidates.isInitialized) return
        candidates.removeAllViews()
        val choices = when {
            symbolMode && composing.isEmpty() -> listOf("，", "。", "？", "！", "、")
            composing.isEmpty() -> listOf("简", "繁")
            else -> candidateWords().ifEmpty { listOf("…") }
        }
        choices.take(5).forEachIndexed { index, word ->
            val item = TextView(this).apply {
                text = word
                textSize = setting("candidate_text_sp", 18).toFloat()
                gravity = Gravity.CENTER
                setTextColor(foreground)
                background = GradientDrawable().apply {
                    setColor(keyColor)
                    cornerRadius = dp((setting("key_radius_dp", 11) - 2).coerceAtLeast(4)).toFloat()
                }
                setOnClickListener {
                    if (symbolMode && composing.isEmpty()) {
                        currentInputConnection?.commitText(word, 1)
                        symbolMode = false
                        refresh()
                    } else if (composing.isNotEmpty()) {
                        if (word != "…") commitCandidate(word)
                    } else if (index < 2) {
                        traditional = index == 1
                        refresh()
                    }
                }
            }
            candidates.addView(item, LinearLayout.LayoutParams(0, dp(setting("candidate_height_dp", 42) - 6), 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            })
        }
    }

    private fun commitCandidate(word: String) {
        if (word != " ") recordSelection(word)
        currentInputConnection?.commitText(if (traditional && word != " ") Traditional.convert(word) else word, 1)
        composing.clear()
        symbolMode = false
        refresh()
    }

    private fun candidateWords(): List<String> {
        if (composing.isEmpty()) return emptyList()
        val raw = PinyinLexicon.candidates(composing.toString(), candidateIndex)
        if (raw.size < 2 || isSensitiveField()) return raw
        val contexts = currentPreviousContexts()
        val prefs = getSharedPreferences("ime_learning", MODE_PRIVATE)
        val global = raw.associateWith { prefs.getInt("word:$it", 0) }
        val contextual = raw.associateWith { word ->
            contexts.sumOf { context ->
                val weight = if (context.length > 1) 2 else 1
                prefs.getInt("context:$context:$word", 0) * weight
            }
        }
        return CandidateRanker.rank(raw, global, contextual)
    }

    private fun currentPreviousContexts(): List<String> {
        if (isSensitiveField()) return emptyList()
        val before = currentInputConnection?.getTextBeforeCursor(32, 0)?.toString().orEmpty()
        return ContextHistory.keys(before)
    }

    private fun isSensitiveField(): Boolean {
        val inputType = currentInputEditorInfo?.inputType ?: return false
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return (inputClass == InputType.TYPE_CLASS_TEXT &&
            variation in setOf(
                InputType.TYPE_TEXT_VARIATION_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            )) || (inputClass == InputType.TYPE_CLASS_NUMBER &&
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    private fun recordSelection(word: String) {
        if (isSensitiveField()) return
        val contexts = currentPreviousContexts()
        val prefs = getSharedPreferences("ime_learning", MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putInt("word:$word", (prefs.getInt("word:$word", 0) + 1).coerceAtMost(1_000_000))
        contexts.forEach { context ->
            val key = "context:$context:$word"
            editor.putInt(key, (prefs.getInt(key, 0) + 1).coerceAtMost(1_000_000))
        }
        editor.apply()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        composing.clear()
        symbolMode = false
        candidateIndex = PinyinLexicon.index(UserDictionaryStore(this).all())
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (::sendButton.isInitialized) sendButton.text = sendLabel()
    }

    private fun isDarkMode(): Boolean = (resources.configuration.uiMode and 0x30) == 0x20
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
