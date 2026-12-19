package com.mahoraga.ai.ui
import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.UUID
/** Explicit playback only; no automatic reading or network voice fallback. */
class LocalReplySpeech(context:Context) {
 @Volatile private var ready=false
 private var engine:TextToSpeech?=TextToSpeech(context){status->ready=status==TextToSpeech.SUCCESS}
 fun read(text:String):String {
  val t=engine ?: return "Leitura encerrada"
  if(!ready)return "Voz ainda indisponível"
  if(!ReplySpeechPolicy.allowed(text,TextToSpeech.getMaxSpeechInputLength()))return "Texto bloqueado ou longo demais para leitura"
  return runCatching {
   val voice=t.voices.orEmpty().filter{ReplySpeechPolicy.voiceAllowed(it.locale.language,it.locale.country,it.isNetworkConnectionRequired,it.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))}.maxByOrNull{it.quality}
    ?: return "Instale uma voz local português Brasil nas configurações Android"
   if(t.setVoice(voice)!=TextToSpeech.SUCCESS || t.voice?.name!=voice.name)return "Voz local indisponível"
   t.setPitch(0.9f);t.setSpeechRate(0.95f)
   if(t.speak(text,TextToSpeech.QUEUE_FLUSH,null,UUID.randomUUID().toString())==TextToSpeech.SUCCESS) "Leitura solicitada ao Android" else "Falha ao solicitar leitura"
  }.getOrElse{"Voz indisponível"}
 }
 fun stop(){engine?.stop()}
 fun close(){ready=false;engine?.stop();engine?.shutdown();engine=null}
}
