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
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val openDictionary = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 28)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        root.addView(TextView(this).apply {
            text = "SimpleIME"
            textSize = 30f
            setTextColor(0xFF202124.toInt())
        })
        root.addView(TextView(this).apply {
            text = "简洁、离线优先的拼音九宫格输入法"
            textSize = 16f
            setPadding(0, 10, 0, 22)
        })
        root.addView(actionButton("① 启用 SimpleIME") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(actionButton("② 选择 SimpleIME") {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        root.addView(TextView(this).apply {
            text = "词库管理"
            textSize = 21f
            setTextColor(0xFF202124.toInt())
            setPadding(0, 28, 0, 8)
        })
        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, 4, 0, 12)
        }
        root.addView(status)
        root.addView(actionButton("导入本地 TXT 词库") { chooseDictionaryFile() })
        root.addView(actionButton("清空已导入词库") {
            UserDictionaryStore(this).clear()
            refreshStatus("已清空用户导入词库。")
        })
        root.addView(TextView(this).apply {
            text = "支持 UTF-8 TXT（词语、拼音、词频以制表符分隔）和 Rime .dict.yaml 词库。\n示例：\n中国\tzhong guo\t10000\n人工智能\tren gong zhi neng\t8000\n\n导入过程完全在本机完成，不会上传词库。"
            textSize = 13f
            setPadding(0, 18, 0, 0)
        })
        root.addView(TextView(this).apply {
            text = "当前版本支持 TXT 和 Rime YAML。搜狗 SCEL 二进制词库解析器将在后续版本加入。"
            textSize = 12f
            setPadding(0, 18, 0, 0)
        })
        refreshStatus()
        setContentView(root)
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
}
