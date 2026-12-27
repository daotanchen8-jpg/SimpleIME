package com.simpleime

/** Small offline seed dictionary for the first build milestone; full local lexicon is next. */
object PinyinLexicon {
 private val entries=mapOf(
  "64" to listOf("你","尼","呢"), "64426" to listOf("你好","拟好"),
  "96" to listOf("我"), "96636" to listOf("我们"),
  "94664486" to listOf("中国"), "94664486736" to listOf("中国人"),
  "36" to listOf("的"), "968" to listOf("有"),
  "4663" to listOf("工作"), "26" to listOf("按","安"),
  "5468426" to listOf("今天"), "9426924" to listOf("现在"),
  "7364968" to listOf("朋友"), "746854" to listOf("手机"),
  "74878" to listOf("输入"), "7487832" to listOf("输入法"),
  "9466936" to listOf("中文"), "78265426" to listOf("软件"),
  "64648426" to listOf("明天"), "3867426" to listOf("多少")
 )
 fun candidates(sequence:String):List<String> =
  if(sequence.isEmpty()) emptyList() else entries[sequence] ?: listOf("…")
}
object Traditional {
 private val map=mapOf(
  '们' to '們','国' to '國','华' to '華','为' to '為','这' to '這','来' to '來',
  '输' to '輸','语' to '語','体' to '體','会' to '會','发' to '發','现' to '現',
  '时' to '時','间' to '間','门' to '門','开' to '開','关' to '關','书' to '書',
  '车' to '車','电' to '電'
 )
 fun convert(text:String)=text.map { map[it] ?: it }.joinToString("")
}
