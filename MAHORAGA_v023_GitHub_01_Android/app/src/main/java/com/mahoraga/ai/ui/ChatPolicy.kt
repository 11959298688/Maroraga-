package com.mahoraga.ai.ui
import java.net.URI
object ChatPolicy {
 fun sourceAllowed(url:String):Boolean = runCatching { val u=URI(url); u.scheme.equals("https",true) && !u.host.isNullOrBlank() && u.userInfo==null }.getOrDefault(false)
 fun reply(text:String):String = if(text.isBlank()) "" else "Senhor Lucas, recebi sua mensagem. Esta sessão local não consulta modelos de IA nem executa ações externas."
}
