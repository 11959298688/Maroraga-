package com.mahoraga.ai.nexus

import java.text.Normalizer
import java.util.Locale

/** Defense in depth for manually entered text; not a complete DLP classifier. */
object RhPrivacyGate {
 fun blocked(text:String):Boolean {
  val normalized=Normalizer.normalize(text,Normalizer.Form.NFKD)
   .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
   .replace(Regex("[\\p{Cf}]"), "")
  return Regex("\\b(totvs|meu[\\s_-]*rh|rh[\\s_-]*lock|espelho[\\s_-]*de[\\s_-]*ponto|registro[\\s_-]*de[\\s_-]*ponto|batida[s]?[\\s_-]*de[\\s_-]*ponto|folha[\\s_-]*de[\\s_-]*ponto)\\b").containsMatchIn(normalized)
 }
 const val message="RH LOCK: conteúdo profissional restrito; nenhuma consulta externa realizada. Use o laboratório isolado."
}
