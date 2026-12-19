package com.mahoraga.ai.field
import java.text.Normalizer
import java.util.Locale
enum class Motion { UNKNOWN, STILL, WALKING }
class MotionEstimator {
 private var quiet=0; private var moving=0
 var state=Motion.UNKNOWN; private set
 fun step(){state=Motion.WALKING;quiet=0;moving=0}
 fun sample(delta:Float):Motion {
  if(!delta.isFinite()) return state
  if(delta>1.2f){moving++;quiet=0;if(moving>=3)state=Motion.WALKING}
  else if(delta<0.35f){quiet++;moving=0;if(quiet>=20)state=Motion.STILL}
  else {quiet=0;moving=0}
  return state
 }
}
object FieldVoicePolicy {
 fun reply(raw:String,motion:Motion,battery:Int?):String {
  val s=Normalizer.normalize(raw.lowercase(Locale.ROOT),Normalizer.Form.NFD).replace(Regex("\\p{M}+"),"").replace(Regex("[^a-z0-9 ]")," ").trim().replace(Regex(" +")," ").removePrefix("mahoraga ")
  val short=motion!=Motion.STILL
  return when(s){
   "bateria","quanto de bateria" -> battery?.let{if(short)"Bateria: $it%." else "Senhor Lucas, a bateria está em $it por cento."}?:"Bateria indisponível."
   "ola","mahoraga" -> if(short)"À disposição." else "À disposição, senhor Lucas."
   "movimento","estou andando" -> when(motion){Motion.WALKING->"Movimento detectado.";Motion.STILL->"Aparentemente parado.";else->"Movimento indefinido."}
   else -> if(short)"Comando não reconhecido." else "Senhor Lucas, diga bateria, movimento ou olá."
  }
 }
}
