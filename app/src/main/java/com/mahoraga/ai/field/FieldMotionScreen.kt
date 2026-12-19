package com.mahoraga.ai.field
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
@Composable fun FieldMotionScreen(battery:Int?,discreet:Boolean){
 val context=LocalContext.current;val owner=LocalLifecycleOwner.current
 var motion by remember{mutableStateOf(Motion.UNKNOWN)};var listening by remember{mutableStateOf(false)};var pending by remember{mutableStateOf<String?>(null)};var status by remember{mutableStateOf("")};var explain by remember{mutableStateOf(false)};var enabled by remember{mutableStateOf(false)}
 val motionService=remember{FieldMotionService(context){motion=it}}
 val voice=remember{FieldVoiceSession(context){text,ok->listening=false;if(ok){pending=text;status="Confirme o comando reconhecido."}else status=text}}
 fun resumed()=owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
 fun startVoice(){if(resumed()){pending=null;listening=true;status="Ouvindo por até 8 segundos…";voice.listen()}}
 val mic=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){if(it)startVoice() else status="Microfone não autorizado."}
 val steps=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){if(resumed()&&enabled)motionService.start(it)}
 DisposableEffect(owner){val observer=LifecycleEventObserver{_,event->when(event){Lifecycle.Event.ON_RESUME->if(enabled)motionService.start(Build.VERSION.SDK_INT<29||context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)==PackageManager.PERMISSION_GRANTED);Lifecycle.Event.ON_PAUSE->{motionService.stop();voice.cancel();listening=false;pending=null;status="";explain=false};else->Unit}};owner.lifecycle.addObserver(observer);onDispose{owner.lifecycle.removeObserver(observer);motionService.stop();voice.close()}}
 Text("Voz e movimento")
 Text(when(motion){Motion.UNKNOWN->"Movimento indefinido";Motion.STILL->"Aparentemente parado";Motion.WALKING->"Movimento detectado (estimativa)"})
 OutlinedButton({enabled=!enabled;if(enabled&&resumed())motionService.start(Build.VERSION.SDK_INT<29||context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)==PackageManager.PERMISSION_GRANTED)else motionService.stop()}){Text(if(enabled)"Desligar sensores" else "Ativar sensores")}
 if(enabled&&Build.VERSION.SDK_INT>=29&&context.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)!=PackageManager.PERMISSION_GRANTED)OutlinedButton({steps.launch(Manifest.permission.ACTIVITY_RECOGNITION)}){Text("Autorizar detector de passos")}
 Button({explain=true},enabled=!listening){Text("Ouvir comando curto")}
 if(explain)AlertDialog(onDismissRequest={explain=false},title={Text("Microfone")},text={Text("Uma sessão de até 8 segundos. O reconhecedor do Android pode usar internet se o modo local não estiver disponível. Não diga dados pessoais.")},confirmButton={TextButton({explain=false;if(context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)startVoice()else mic.launch(Manifest.permission.RECORD_AUDIO)}){Text("Autorizar escuta")}},dismissButton={TextButton({explain=false}){Text("Cancelar")}})
 if(listening)OutlinedButton({voice.cancel();listening=false;status="Escuta cancelada."}){Text("Parar escuta")}
 Text(status)
 pending?.let{command->Text(if(discreet)"Comando oculto: desative discrição para conferir." else command);Button({val reply=FieldVoicePolicy.reply(command,motion,battery);pending=null;status=reply;voice.speak(reply)},enabled=!discreet){Text("Confirmar comando")};OutlinedButton({pending=null;status="Descartado."}){Text("Descartar")}}
}
