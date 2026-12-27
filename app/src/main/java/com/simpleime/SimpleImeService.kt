package com.simpleime

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class SimpleImeService : InputMethodService() {
 private lateinit var root:LinearLayout
 private lateinit var candidates:LinearLayout
 private val composing=StringBuilder()
 private var traditional=false\n private val importedDictionary by lazy { UserDictionaryStore(this).all() }

 override fun onCreateInputView():View {
  val dark=(resources.configuration.uiMode and 0x30)==0x20
  val bg=if(dark) 0xFF202124.toInt() else 0xFFE9EDF3.toInt()
  val keyBg=if(dark) 0xFF35383D.toInt() else Color.WHITE
  val fg=if(dark) Color.WHITE else 0xFF202124.toInt()
  root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(5,7,5,7); setBackgroundColor(bg) }
  candidates=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
  root.addView(candidates,LinearLayout.LayoutParams(-1,dp(42)))
  renderCandidates(fg,keyBg)
  val rows=listOf(listOf("1\n符号","2\nABC","3\nDEF"),listOf("4\nGHI","5\nJKL","6\nMNO"),listOf("7\nPQRS","8\nTUV","9\nWXYZ"),listOf("简/繁","0\n空格","⌫"))
  rows.forEachIndexed { r,row ->
   val line=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER }
   row.forEachIndexed { c,label ->
    val v=key(label,keyBg,fg)
    line.addView(v,LinearLayout.LayoutParams(0,dp(if(r==3)48 else 51),1f).apply { setMargins(3,3,3,3) })
    v.setOnClickListener { onKey(r,c) }
   }
   root.addView(line)
  }
  return root
 }
 private fun key(label:String,color:Int,fg:Int)=TextView(this).apply {
  text=label; textSize=if(label.contains("\n"))16f else 14f; gravity=Gravity.CENTER; setTextColor(fg)
  background=GradientDrawable().apply { setColor(color); cornerRadius=dp(9).toFloat() }
 }
 private fun onKey(row:Int,col:Int) {
  val ic=currentInputConnection ?: return
  if(row==3 && col==2) {
   if(composing.isNotEmpty()) { composing.deleteCharAt(composing.length-1); if(composing.isEmpty()) ic.finishComposingText() else ic.setComposingText(composing,1); refresh() }
   else ic.deleteSurroundingText(1,0)
   return
  }
  if(row==3 && col==0) { if(composing.isNotEmpty()) PinyinLexicon.candidates(composing.toString(), importedDictionary).firstOrNull()?.let { commitCandidate(it) } else { traditional=!traditional; refresh() }; return }
  if(row==3 && col==1) { if(composing.isNotEmpty()) PinyinLexicon.candidates(composing.toString()).firstOrNull()?.let { commitCandidate(it) } else ic.commitText(" ",1); return }
  if(row==0 && col==0) { ic.commitText("，。？！",1); return }
  val digit=if(row==3) "0" else (row*3+col+1).toString()
  if(digit=="0") ic.commitText(" ",1) else { composing.append(digit); ic.setComposingText(composing,1); refresh() }
 }
 private fun refresh() {
  val dark=(resources.configuration.uiMode and 0x30)==0x20
  renderCandidates(if(dark)Color.WHITE else 0xFF202124.toInt(),if(dark)0xFF35383D.toInt() else Color.WHITE)
 }
 private fun renderCandidates(fg:Int,keyBg:Int) {
  if(!::candidates.isInitialized)return
  candidates.removeAllViews()
  val choices=if(composing.isEmpty()) listOf("简","繁") else PinyinLexicon.candidates(composing.toString()).ifEmpty { listOf("…") }
  choices.take(5).forEachIndexed { index,word ->
   val item=TextView(this).apply {
    text=word; textSize=17f; gravity=Gravity.CENTER; setTextColor(fg)
    background=GradientDrawable().apply { setColor(keyBg); cornerRadius=dp(7).toFloat() }
    setOnClickListener { if(composing.isNotEmpty()) { if(word!="…") commitCandidate(word) } else if(index<2){traditional=index==1;refresh()} }
   }
   candidates.addView(item,LinearLayout.LayoutParams(0,dp(36),1f).apply { setMargins(2,2,2,2) })
  }
 }
 private fun commitCandidate(word:String) {
  currentInputConnection?.commitText(if(traditional)Traditional.convert(word) else word,1)
  composing.clear(); refresh()
 }
 override fun onStartInput(attribute:EditorInfo?,restarting:Boolean) { super.onStartInput(attribute,restarting); composing.clear() }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}
