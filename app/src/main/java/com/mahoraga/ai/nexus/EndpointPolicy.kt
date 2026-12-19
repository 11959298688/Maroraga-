package com.mahoraga.ai.nexus

import java.net.URI

/** Exact provider destination; no arbitrary hosts, ports, credentials or query strings. */
object EndpointPolicy {
 fun allows(provider:String, endpoint:String, model:String):Boolean {
  val expected=when(provider){
   "ChatGPT" -> "https://api.openai.com/v1/chat/completions"
   "DeepSeek" -> "https://api.deepseek.com/chat/completions"
   "Grok" -> "https://api.x.ai/v1/chat/completions"
   "Claude" -> "https://api.anthropic.com/v1/messages"
   "Gemini" -> { if(!model.matches(Regex("[A-Za-z0-9._-]+"))) return false; "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent" }
   else -> return false
  }
  return endpoint==expected && runCatching { val u=URI(endpoint); u.scheme=="https" && u.userInfo==null && u.port == -1 && u.query==null && u.fragment==null }.getOrDefault(false)
 }
}
