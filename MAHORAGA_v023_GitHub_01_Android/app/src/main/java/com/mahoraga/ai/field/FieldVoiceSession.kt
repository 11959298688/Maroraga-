package com.mahoraga.ai.field
import android.content.Context
import android.content.Intent
import android.os.*
import android.speech.*
import android.speech.tts.TextToSpeech
import java.util.Locale
class FieldVoiceSession(private val context:Context,private val report:(String,Boolean)->Unit){
 private val handler=Handler(Looper.getMainLooper());private var recognizer:SpeechRecognizer?=null;private var generation=0;private var ready=false;private var closed=false
 private val tts=TextToSpeech(context){ready=it==TextToSpeech.SUCCESS && !closed}
 private val timeout=Runnable{cancel();report("Tempo de escuta encerrado.",false)}
 fun cancel(){generation++;handler.removeCallbacks(timeout);recognizer?.cancel();recognizer?.destroy();recognizer=null;tts.stop()}
 fun listen(){cancel();if(closed)return;val token=generation
  try{
   if(!SpeechRecognizer.isRecognitionAvailable(context)){report("Reconhecimento indisponível.",false);return}
   val r=if(Build.VERSION.SDK_INT>=31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) SpeechRecognizer.createOnDeviceSpeechRecognizer(context) else SpeechRecognizer.createSpeechRecognizer(context)
   recognizer=r
   r.setRecognitionListener(object:RecognitionListener{
    override fun onReadyForSpeech(p:Bundle?){};override fun onBeginningOfSpeech(){};override fun onRmsChanged(v:Float){};override fun onBufferReceived(b:ByteArray?){};override fun onEndOfSpeech(){};override fun onPartialResults(b:Bundle?){};override fun onEvent(t:Int,b:Bundle?){}
    override fun onError(error:Int){if(token==generation){cancel();report("Falha de reconhecimento ($error).",false)}}
    override fun onResults(b:Bundle?){if(token!=generation)return;val text=b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty();cancel();report(text,text.isNotBlank())}
   })
   r.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-BR").putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true).putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1));handler.postDelayed(timeout,8000)
  }catch(_:Exception){cancel();report("Não foi possível iniciar a escuta.",false)}
 }
 fun speak(text:String){if(ready && !closed && tts.setLanguage(Locale.forLanguageTag("pt-BR"))>=0){tts.setPitch(.8f);tts.setSpeechRate(.95f);tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"field")}}
 fun close(){closed=true;cancel();tts.shutdown()}
}
