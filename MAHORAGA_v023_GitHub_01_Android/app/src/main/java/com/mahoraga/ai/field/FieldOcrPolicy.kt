package com.mahoraga.ai.field
object FieldOcrPolicy {
 const val MAX_CHARS = 20000
 fun normalize(text:String)=text.trim().take(MAX_CHARS)
 fun canExport(text:String,discreet:Boolean)=!discreet && text.isNotBlank()
}
