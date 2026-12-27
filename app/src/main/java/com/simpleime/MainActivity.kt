package com.simpleime

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val openDictionary = 4102
    private val prefs by lazy { getSharedPreferences("ime_settings", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(24))
            gravity = Gravity.CENTER_HORIZONTAL
        }
        root.addView(TextView(this).apply {
            text = "SimpleIME"
            textSize = 30f
            setTextColor(0xFF202124.toInt())
        })
        root.addView(TextView(this).apply {
            text = "简洁、离线优先的拼音九宫格输入法"
            textSize = 15f
            setPadding(0, dp(8), 0, dp(18))
        })
        root.addView(actionButton("① 启用 SimpleIME") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(actionButton("② 选择 SimpleIME") {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })

        sectionTitle(root, "外观与尺寸")
        addSlider(root, "候选字大小", "candidate_text_sp", 14, 28, 18, "sp")
        addSlider(root, "按键文字大小", "key_text_sp", 12, 24, 16, "sp")
        addSlider(root, "键盘按键高度", "key_height_dp", 40, 64, 50, "dp")
        addSlider(root, "候选栏高度", "candidate_height_dp", 34, 56, 42, "dp")
        addSlider(root, "按键圆角", "key_radius_dp", 6, 20, 11, "dp")

        sectionTitle(root, "词库管理")
        status = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFF5F6368.toInt())
            setPadding(0, dp(4), 0, dp(10))
        }
        root.addView(status)
        root.addView(actionButton("导入本地 TXT / Rime YAML 词库") { chooseDictionaryFile() })
        root.addView(actionButton("清空已导入词库") {
            UserDictionaryStore(this).clear()
            refreshStatus("已清空用户导入词库。")
        })
        root.addView(TextView(this).apply {
            text = "支持 UTF-8 TSV（词语、拼音、词频以制表符分隔）和 Rime .dict.yaml。导入完全在本机完成，不会上传词库。搜狗 SCEL 解析及大型内置词库将在后续版本完善。"
            textSize = 12f
            setTextColor(0xFF777777.toInt())
            setPadding(0, dp(12), 0, 0)
        })
        refreshStatus()
        setContentView(root)
    }

    private fun sectionTitle(root: LinearLayout, title: String) {
        root.addView(TextView(this).apply {
            text = title
            textSize = 19f
            setTextColor(0xFF202124.toInt())
            setPadding(0, dp(22), 0, dp(8))
        })
    }

    private fun addSlider(root: LinearLayout, title: String, key: String, min: Int, max: Int, default: Int, unit: String) {
        val label = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFF30343B.toInt())
            setPadding(0, dp(8), 0, 0)
        }
        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = (prefs.getInt(key, default).coerceIn(min, max) - min)
        }
        fun updateLabel(value: Int) { label.text = "$title    $value $unit" }
        updateLabel(min + seek.progress)
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = min + progress
                updateLabel(value)
                if (fromUser) prefs.edit().putInt(key, value).apply()
            }
            override fun onStartTrackingTouch(bar: SeekBar?) = Unit
            override fun onStopTrackingTouch(bar: SeekBar?) = Unit
        })
        root.addView(label)
        root.addView(seek)
    }

    private fun chooseDictionaryFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("text/plain", "text/yaml", "application/x-yaml"))
        }
        startActivityForResult(intent, openDictionary)
    }

    @Deprecated("Use Activity Result APIs in a later UI refactor")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != openDictionary || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        try {
            val content = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: throw IllegalStateException("无法读取所选文件")
            val imported = UserDictionaryStore(this).importText(content)
            refreshStatus("本次识别并导入 $imported 条词条。")
        } catch (error: Exception) {
            refreshStatus("导入失败：${error.message ?: "文件格式或编码不正确"}")
        }
    }

    private fun refreshStatus(message: String? = null) {
        val count = UserDictionaryStore(this).all().size
        status.text = (message?.plus("\n") ?: "") + "已保存用户词条：$count 条"
    }

    private fun actionButton(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
