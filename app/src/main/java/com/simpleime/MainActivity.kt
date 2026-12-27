package com.simpleime

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(28,36,28,28); gravity=Gravity.CENTER_HORIZONTAL }
  root.addView(TextView(this).apply { text="SimpleIME"; textSize=30f; setTextColor(0xFF202124.toInt()) })
  root.addView(TextView(this).apply { text="简洁、离线优先的拼音九宫格输入法"; textSize=16f; setPadding(0,12,0,28) })
  root.addView(actionButton("① 启用 SimpleIME") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) })
  root.addView(actionButton("② 选择 SimpleIME") { (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() })
  root.addView(TextView(this).apply { text="当前为早期开发版。启用后，可在任意输入框切换使用。"; textSize=13f; setPadding(0,24,0,0) })
  setContentView(root)
 }
 private fun actionButton(label:String, action:()->Unit)=Button(this).apply { text=label; isAllCaps=false; setOnClickListener { action() } }
}
