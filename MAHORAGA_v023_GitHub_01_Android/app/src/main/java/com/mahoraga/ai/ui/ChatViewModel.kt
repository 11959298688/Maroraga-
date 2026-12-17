package com.mahoraga.ai.ui
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
 data class ChatSource(val label:String,val url:String)
 data class ChatMessage(val user:Boolean,val text:String,val sources:List<ChatSource> = emptyList())
class ChatViewModel:ViewModel(){
 private val items=MutableStateFlow(listOf(ChatMessage(false,"Olá, senhor Lucas. À disposição.")))
 val messages=items.asStateFlow()
 fun send(text:String){val clean=text.trim().take(4000);if(clean.isEmpty())return;append(ChatMessage(true,clean),ChatMessage(false,ChatPolicy.reply(clean)))}
 fun voice(text:String,reply:String){if(text.isNotBlank())append(ChatMessage(true,text.take(4000)),ChatMessage(false,reply))}
 private fun append(vararg messages:ChatMessage){items.value=(items.value+messages).takeLast(100)}
}
