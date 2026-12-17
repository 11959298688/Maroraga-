package com.mahoraga.ai.domain
import java.text.Normalizer
import java.util.Locale
object VoiceCommands {
 fun normalize(text:String)=Normalizer.normalize(text,Normalizer.Form.NFD).replace(Regex("\\p{M}+"),"").lowercase(Locale.ROOT).replace(Regex("[^a-z0-9 ]")," ").trim().replace(Regex("\\s+")," ")
 fun invoked(text:String):Boolean = Regex("^(?:tesouro sagrado )?mahoraga(?: |$)").containsMatchIn(normalize(text))
 fun reply(tone:String)=when(normalize(tone)){"direto"->"Sim, senhor Lucas.";"amigavel"->"Olá, senhor Lucas! Como posso ajudar?";"profissional"->"À disposição, senhor Lucas. Qual é a tarefa?";else->"À disposição, senhor Lucas. Como posso ajudá-lo?"}
 fun pitch(profile:String)=if(normalize(profile) in setOf("marques","grave")) .78f else 1f
}
