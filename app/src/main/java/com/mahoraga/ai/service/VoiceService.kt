package com.mahoraga.ai.service

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.media.AudioDeviceInfo
import android.os.*
import android.speech.*
import android.speech.tts.*
import com.mahoraga.ai.MainActivity
import com.mahoraga.ai.data.Prefs
import com.mahoraga.ai.domain.VoiceCommands
import com.mahoraga.ai.ui.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.Locale

class VoiceService : Service(), RecognitionListener {
 companion object {
  const val CHAT="com.mahoraga.ai.VOICE_CHAT"
  data class ChatResult(val phrase:String,val reply:String)
  private val chatMutable=MutableStateFlow<ChatResult?>(null)
  val chatResult=chatMutable.asStateFlow()
  fun consumeChat(){chatMutable.value=null}
  private val listeningMutable=MutableStateFlow(false)
  val listening=listeningMutable.asStateFlow()
  const val STOP="com.mahoraga.ai.VOICE_STOP"
  private val mutable=MutableStateFlow("Voz inativa")
  val status=mutable.asStateFlow()
 }
 private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
 private var recognizer:SpeechRecognizer?=null
 private var tts:TextToSpeech?=null
 private var chat=false
 private var ready=false
 private var running=false
 private var routed=false
 private var profile="Marquês"
 private var tone="Calmo"
 private val audio by lazy { getSystemService(AudioManager::class.java) }
 override fun onBind(intent:Intent?):IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
  if(intent?.action==STOP){stopSelf();return START_NOT_STICKY}
  if(running)return START_NOT_STICKY
  if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){mutable.value="Microfone não autorizado";stopSelf();return START_NOT_STICKY}
  val nm=getSystemService(NotificationManager::class.java)
  nm.createNotificationChannel(NotificationChannel("voice","Mahoraga — voz",NotificationManager.IMPORTANCE_LOW))
  val stop=PendingIntent.getService(this,71,Intent(this,VoiceService::class.java).setAction(STOP),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
  val open=PendingIntent.getActivity(this,72,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
  val notification=Notification.Builder(this,"voice").setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle("Mahoraga — sessão de voz").setContentText("Microfone autorizado • toque para abrir").setContentIntent(open).setOngoing(true).addAction(Notification.Action.Builder(null,"Parar",stop).build()).build()
  try { if(Build.VERSION.SDK_INT>=29) startForeground(71,notification,ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE) else startForeground(71,notification) } catch(e:Exception){mutable.value="Android bloqueou o serviço de microfone";stopSelf();return START_NOT_STICKY}
  running=true
  chat=intent?.action==CHAT
  if(chat)chatMutable.value=null
  scope.launch {
   try {
    val prefs=Prefs(this@VoiceService);profile=prefs.voiceProfile.first();tone=prefs.tom.first()
    routeBluetooth()
    if(chat){listen();return@launch} // Transcription does not depend on speech synthesis.
    tts=TextToSpeech(this@VoiceService){ code -> scope.launch { if(!running)return@launch; val engine=tts; ready=code==TextToSpeech.SUCCESS && engine!=null && engine.setLanguage(Locale.forLanguageTag("pt-BR"))>=0; listen() } }
    delay(8000);if(running && !ready && recognizer==null){mutable.value="Tempo limite de inicialização";stopSelf()}
   } catch(e:Exception){mutable.value="Falha ao iniciar voz";stopSelf()}
  }
  return START_NOT_STICKY
 }
 private fun routeBluetooth(){
  if(Build.VERSION.SDK_INT>=31 && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED){
   runCatching { val device=audio.availableCommunicationDevices.firstOrNull{it.type==AudioDeviceInfo.TYPE_BLUETOOTH_SCO || it.type==AudioDeviceInfo.TYPE_BLE_HEADSET}; if(device!=null)routed=audio.setCommunicationDevice(device) }
  }
 }
 private fun listen(){
  if(!running)return
  if(chat && (Build.VERSION.SDK_INT<31 || !SpeechRecognizer.isOnDeviceRecognitionAvailable(this))){
   fail("Reconhecimento local indisponível. Use o teclado; nenhuma alternativa de voz online será acionada.");return
  }
  if(!chat && !SpeechRecognizer.isRecognitionAvailable(this)){fail("Reconhecimento indisponível");return}
  try { recognizer=(if(chat) SpeechRecognizer.createOnDeviceSpeechRecognizer(this) else SpeechRecognizer.createSpeechRecognizer(this)).also{it.setRecognitionListener(this);it.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"pt-BR").putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true))}; listeningMutable.value=true; WheelBus.update(WheelState.LISTEN);mutable.value="Ouvindo uma frase em pt-BR"; scope.launch { delay(30000); if(running && recognizer!=null)fail("Tempo limite de escuta") } }catch(e:Exception){fail("Falha ao abrir reconhecimento")}
 }
 private fun fail(message:String){mutable.value=message;WheelBus.update(WheelState.ERROR);stopSelf()}
 override fun onResults(results:Bundle?){
  if(!running)return
  listeningMutable.value=false;recognizer?.destroy();recognizer=null
  val phrase=results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
  if(!chat && !VoiceCommands.invoked(phrase)){mutable.value="Invocação não reconhecida";stopSelf();return}
  WheelBus.update(WheelState.THINK)
  if(chat){chatMutable.value=ChatResult(phrase,"");mutable.value="Revise a transcrição no chat antes de enviar";stopSelf();return}
  val reply=VoiceCommands.reply(tone);mutable.value=reply
  val engine=tts
  if(!ready||engine==null){mutable.value="$reply (síntese indisponível)";stopSelf();return}
  engine.setPitch(VoiceCommands.pitch(profile));engine.setSpeechRate(.88f)
  engine.setOnUtteranceProgressListener(object:UtteranceProgressListener(){override fun onStart(id:String?){};override fun onDone(id:String?){scope.launch{stopSelf()}};override fun onError(id:String?){scope.launch{fail("Falha na síntese")}}})
  if(engine.speak(reply,TextToSpeech.QUEUE_FLUSH,null,"mahoraga_reply")==TextToSpeech.ERROR){fail("Falha na síntese");return}
  scope.launch{delay(15000);if(running)stopSelf()}
 }
 override fun onError(error:Int){fail("Reconhecimento encerrado: código $error")}
 override fun onReadyForSpeech(params:Bundle?){};override fun onBeginningOfSpeech(){};override fun onRmsChanged(rmsdB:Float){};override fun onBufferReceived(buffer:ByteArray?){};override fun onEndOfSpeech(){listeningMutable.value=false};override fun onPartialResults(partialResults:Bundle?){};override fun onEvent(eventType:Int,params:Bundle?){}
 override fun onDestroy(){listeningMutable.value=false;running=false;scope.cancel();recognizer?.destroy();tts?.stop();tts?.shutdown();if(Build.VERSION.SDK_INT>=31 && routed)runCatching{audio.clearCommunicationDevice()};stopForeground(STOP_FOREGROUND_REMOVE);if(WheelBus.state.value!=WheelState.ERROR)WheelBus.update(WheelState.IDLE);super.onDestroy()}
}
