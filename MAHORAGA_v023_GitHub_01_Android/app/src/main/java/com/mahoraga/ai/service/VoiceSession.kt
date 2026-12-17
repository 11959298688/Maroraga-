package com.mahoraga.ai.service
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.*
import android.speech.tts.TextToSpeech
import java.util.Locale
class VoiceSession(private val context:Context,private val result:(String)->Unit):RecognitionListener {
 private var recognizer:SpeechRecognizer?=null
 private var ready=false
 private val tts=TextToSpeech(context){ready=it==TextToSpeech.SUCCESS}
 fun listen(){if(!SpeechRecognizer.isRecognitionAvailable(context)){result("Reconhecimento indisponível");return};recognizer?.destroy();recognizer=SpeechRecognizer.createSpeechRecognizer(context).also{it.setRecognitionListener(this);it.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-BR"))}}
 fun speak(text:String,grave:Boolean=true){if(ready){tts.language=Locale.forLanguageTag("pt-BR");tts.setPitch(if(grave).8f else 1f);tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"reply")}}
 override fun onResults(b:Bundle?){val text=b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty();result(text);if(text.contains("mahoraga",true))speak("À disposição, senhor Lucas")}
 override fun onError(error:Int){result("Erro de voz: $error")}
 override fun onReadyForSpeech(p:Bundle?){};override fun onBeginningOfSpeech(){};override fun onRmsChanged(v:Float){};override fun onBufferReceived(b:ByteArray?){};override fun onEndOfSpeech(){};override fun onPartialResults(b:Bundle?){};override fun onEvent(t:Int,b:Bundle?){}
 fun close(){recognizer?.destroy();tts.shutdown()}
}
