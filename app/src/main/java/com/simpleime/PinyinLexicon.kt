package com.simpleime

/** Tiny offline seed dictionary for the first UI/build milestone; to be replaced by a full local lexicon. */
object PinyinLexicon {
 private val entries=mapOf(
  "9464" to listOf("你好","你们"), "946" to listOf("你好","你"), "426" to listOf("我","我们"),
  "9426" to listOf("中国","中华"), "9448" to listOf("中国人"), "364" to listOf("多","对"),
  "968" to listOf("有","又"), "4663" to listOf("工作"), "266" to listOf("安","按"),
  "548" to listOf("今天"), "926" to listOf("现在"), "786" to listOf("朋友"),
  "546" to listOf("手机"), "7464" to listOf("输入"), "74648" to listOf("输入法"),
  "5664" to listOf("中文"), "8443" to listOf("软件"), "668" to listOf("明天"), "3648" to listOf("多少")
 )
 fun candidates(sequence:String):List<String> = if(sequence.isEmpty()) emptyList() else entries[sequence] ?: listOf("…")
}
object Traditional {
 private val map=mapOf('们' to '們','国' to '國','华' to '華','为' to '為','这' to '這','来' to '來','输' to '輸','语' to '語','体' to '體','会' to '會','发' to '發','现' to '現','时' to '時','间' to '間','门' to '門','开' to '開','关' to '關','书' to '書','车' to '車','电' to '電')
 fun convert(text:String)=text.map { map[it] ?: it }.joinToString("")
}
