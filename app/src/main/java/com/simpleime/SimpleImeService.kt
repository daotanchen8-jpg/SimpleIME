package com.simpleime

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class SimpleImeService : InputMethodService() {
    private lateinit var root: LinearLayout
    private lateinit var candidates: LinearLayout
    private val composing = StringBuilder()
    private var traditional = false
    private val importedDictionary by lazy { UserDictionaryStore(this).all() }

    override fun onCreateInputView(): View {
        val dark = isDarkMode()
        val backgroundColor = if (dark) 0xFF202124.toInt() else 0xFFE9EDF3.toInt()
        val keyColor = if (dark) 0xFF35383D.toInt() else Color.WHITE
        val foregroundColor = if (dark) Color.WHITE else 0xFF202124.toInt()

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(7), dp(5), dp(7))
            setBackgroundColor(backgroundColor)
        }
        candidates = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(candidates, LinearLayout.LayoutParams(-1, dp(42)))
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
                val view = makeKey(label, keyColor, foregroundColor)
                line.addView(view, keyLayoutParams(1f, 51))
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
            val view = makeKey(label, keyColor, foregroundColor)
            bottom.addView(view, keyLayoutParams(1f, 48))
            view.setOnClickListener { onControlKey(index) }
        }
        val send = makeKey(sendLabel(), 0xFF2563EB.toInt(), Color.WHITE)
        bottom.addView(send, keyLayoutParams(1.15f, 48))
        send.setOnClickListener { onSendKey() }
        root.addView(bottom)
        return root
    }

    private fun makeKey(label: String, color: Int, foreground: Int): TextView =
        TextView(this).apply {
            text = label
            textSize = if (label.contains("\n")) 16f else 14f
            gravity = Gravity.CENTER
            setTextColor(foreground)
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = dp(11).toFloat()
            }
        }

    private fun keyLayoutParams(weight: Float, heightDp: Int) =
        LinearLayout.LayoutParams(0, dp(heightDp), weight).apply {
            setMargins(dp(3), dp(3), dp(3), dp(3))
        }

    private fun onDigitKey(row: Int, column: Int) {
        val digit = (row * 3 + column + 1).toString()
        composing.append(digit)
        currentInputConnection?.setComposingText(composing, 1)
        refresh()
    }

    private fun onControlKey(index: Int) {
        val connection = currentInputConnection ?: return
        when (index) {
            0 -> {
                if (composing.isNotEmpty()) {
                    val candidate = PinyinLexicon.candidates(composing.toString(), importedDictionary).firstOrNull()
                    if (candidate != null) commitCandidate(candidate)
                } else {
                    traditional = !traditional
                    refresh()
                }
            }
            1 -> {
                if (composing.isNotEmpty()) {
                    PinyinLexicon.candidates(composing.toString(), importedDictionary)
                        .firstOrNull()?.let { commitCandidate(it) }
                } else connection.commitText(" ", 1)
            }
            2 -> {
                if (composing.isNotEmpty()) {
                    composing.deleteCharAt(composing.length - 1)
                    if (composing.isEmpty()) connection.finishComposingText()
                    else connection.setComposingText(composing, 1)
                    refresh()
                } else connection.deleteSurroundingText(1, 0)
            }
        }
    }

    private fun onSendKey() {
        if (composing.isNotEmpty()) {
            PinyinLexicon.candidates(composing.toString(), importedDictionary)
                .firstOrNull()?.let { commitCandidate(it) }
            return
        }
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val handled = when (action) {
            EditorInfo.IME_ACTION_GO,
            EditorInfo.IME_ACTION_SEARCH,
            EditorInfo.IME_ACTION_SEND,
            EditorInfo.IME_ACTION_NEXT,
            EditorInfo.IME_ACTION_DONE,
            EditorInfo.IME_ACTION_PREVIOUS -> currentInputConnection?.performEditorAction(action) == true
            else -> false
        }
        if (!handled) currentInputConnection?.commitText("\n", 1)
    }

    private fun sendLabel(): String {
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
        return when (action) {
            EditorInfo.IME_ACTION_SEARCH -> "搜索"
            EditorInfo.IME_ACTION_GO -> "前往"
            EditorInfo.IME_ACTION_SEND -> "发送"
            EditorInfo.IME_ACTION_DONE -> "完成"
            EditorInfo.IME_ACTION_NEXT -> "下一步"
            else -> "↵"
        }
    }

    private fun refresh() {
        val dark = isDarkMode()
        renderCandidates(
            if (dark) Color.WHITE else 0xFF202124.toInt(),
            if (dark) 0xFF35383D.toInt() else Color.WHITE
        )
    }

    private fun renderCandidates(foreground: Int, keyColor: Int) {
        if (!::candidates.isInitialized) return
        candidates.removeAllViews()
        val choices = if (composing.isEmpty()) {
            listOf("简", "繁")
        } else {
            PinyinLexicon.candidates(composing.toString(), importedDictionary).ifEmpty { listOf("…") }
        }
        choices.take(5).forEachIndexed { index, word ->
            val item = TextView(this).apply {
                text = word
                textSize = 17f
                gravity = Gravity.CENTER
                setTextColor(foreground)
                background = GradientDrawable().apply {
                    setColor(keyColor)
                    cornerRadius = dp(9).toFloat()
                }
                setOnClickListener {
                    if (composing.isNotEmpty()) {
                        if (word != "…") commitCandidate(word)
                    } else if (index < 2) {
                        traditional = index == 1
                        refresh()
                    }
                }
            }
            candidates.addView(item, LinearLayout.LayoutParams(0, dp(36), 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            })
        }
    }

    private fun commitCandidate(word: String) {
        currentInputConnection?.commitText(if (traditional) Traditional.convert(word) else word, 1)
        composing.clear()
        refresh()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        composing.clear()
    }

    private fun isDarkMode(): Boolean =
        (resources.configuration.uiMode and 0x30) == 0x20

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
