package com.simpleime

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.text.InputType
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
    private var importedDictionary: List<DictionaryEntry> = emptyList()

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
            setPadding(dp(5), dp(7), dp(5), dp(7))
            setBackgroundColor(backgroundColor)
        }
        candidates = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(candidates, LinearLayout.LayoutParams(-1, dp(setting("candidate_height_dp", 42))))
        renderCandidates(foregroundColor, keyColor)

        val rows = listOf(
            listOf("1\n符号", "2\nABC", "3\nDEF"),
            listOf("4\nGHI", "5\nJKL", "6\nMNO"),
            listOf("7\nPQRS", "8\nTUV", "9\nWXYZ")
        )
        rows.forEachIndexed { rowIndex, row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEachIndexed { columnIndex, label ->
                val view = makeKey(label, keyColor, foregroundColor, keyRadius)
                line.addView(view, keyLayoutParams(1f, keyHeight))
                view.setOnClickListener { onDigitKey(rowIndex, columnIndex) }
            }
            root.addView(line)
        }

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val controls = listOf("简/繁", "0\n空格", "⌫")
        controls.forEachIndexed { index, label ->
            val view = makeKey(label, keyColor, foregroundColor, keyRadius)
            bottom.addView(view, keyLayoutParams(1f, keyHeight))
            view.setOnClickListener { onControlKey(index) }
        }
        sendButton = makeKey(sendLabel(), 0xFF2563EB.toInt(), Color.WHITE, keyRadius)
        bottom.addView(sendButton, keyLayoutParams(1.15f, keyHeight))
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
        // The 1 key opens punctuation; 2-9 build the internal T9 code.
        if (row == 0 && column == 0) {
            symbolMode = true
            refresh()
            return
        }
        symbolMode = false
        val digit = (row * 3 + column + 1).toString()
        composing.append(digit)
        refresh()
    }

    private fun onControlKey(index: Int) {
        val connection = currentInputConnection ?: return
        when (index) {
            0 -> {
                if (composing.isNotEmpty()) {
                    candidateWords().firstOrNull()?.let { commitCandidate(it) }
                } else {
                    traditional = !traditional
                    refresh()
                }
            }
            1 -> {
                if (composing.isNotEmpty()) {
                    candidateWords().firstOrNull()?.let { commitCandidate(it) }
                } else connection.commitText(" ", 1)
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
        recordSelection(word)
        currentInputConnection?.commitText(if (traditional) Traditional.convert(word) else word, 1)
        composing.clear()
        symbolMode = false
        refresh()
    }


    /**
     * Lightweight local adaptive ranking. This first iteration uses the
     * preceding character; a sentence model will replace it after the input
     * pipeline and evaluation suite are stable.
     */
    private fun candidateWords(): List<String> {
        if (composing.isEmpty()) return emptyList()
        val raw = PinyinLexicon.candidates(composing.toString(), importedDictionary)
        if (raw.size < 2 || isSensitiveField()) return raw
        val previous = currentPreviousContext()
        val prefs = getSharedPreferences("ime_learning", MODE_PRIVATE)
        val global = raw.associateWith { prefs.getInt("word:$it", 0) }
        val contextual = raw.associateWith { word ->
            if (previous.isEmpty()) 0 else prefs.getInt("context:$previous:$word", 0)
        }
        return CandidateRanker.rank(raw, global, contextual)
    }

    private fun currentPreviousContext(): String {
        if (isSensitiveField()) return ""
        val before = currentInputConnection?.getTextBeforeCursor(32, 0)?.toString().orEmpty()
        return before.lastOrNull()?.takeUnless { it.isWhitespace() }?.toString().orEmpty()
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
        val previous = currentPreviousContext()
        val prefs = getSharedPreferences("ime_learning", MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putInt("word:$word", (prefs.getInt("word:$word", 0) + 1).coerceAtMost(1_000_000))
        if (previous.isNotEmpty()) {
            val key = "context:$previous:$word"
            editor.putInt(key, (prefs.getInt(key, 0) + 1).coerceAtMost(1_000_000))
        }
        editor.apply()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        composing.clear()
        symbolMode = false
        importedDictionary = UserDictionaryStore(this).all()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (::sendButton.isInitialized) sendButton.text = sendLabel()
    }

    private fun isDarkMode(): Boolean = (resources.configuration.uiMode and 0x30) == 0x20
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
