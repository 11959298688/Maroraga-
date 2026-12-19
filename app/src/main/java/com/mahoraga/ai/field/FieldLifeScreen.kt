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
import kotlinx.coroutines.*
import java.text.DateFormat
import java.util.Date
@Composable fun FieldLifeScreen(discreet:Boolean){
 val c=LocalContext.current;val owner=LocalLifecycleOwner.current;val scope=rememberCoroutineScope();val dao=remember{FieldLifeDatabase.get(c).notes()};val notes by dao.notes().collectAsState(initial=emptyList())
 var input by remember{mutableStateOf("")};var pending by remember{mutableStateOf<LifeCommand?>(null)};var status by remember{mutableStateOf("")};var events by remember{mutableStateOf(emptyList<FieldAppointment>())};var showNotes by remember{mutableStateOf(false)};var alerts by remember{mutableStateOf(false)};var resumed by remember{mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))};var listening by remember{mutableStateOf(false)};var lastAlert by remember{mutableStateOf<Pair<Long,Long>?>(null)}
 val voice=remember{FieldVoiceSession(c){text,ok->listening=false;if(ok){input=text;pending=FieldLifePolicy.parse(text);status=if(pending==null)"Comando não reconhecido" else "Revise e confirme"}else status=text}}
 fun allowed()=c.checkSelfPermission(Manifest.permission.READ_CALENDAR)==PackageManager.PERMISSION_GRANTED
 fun read(){scope.launch{try{events=FieldLifeAndroid.agenda(c);status=if(allowed())"Agenda consultada" else "Calendário não autorizado"}catch(e:Exception){if(e is CancellationException)throw e;status="Agenda indisponível"}}}
 val calendar=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){if(it)read()else status="Calendário não autorizado"}
 val mic=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){if(it&&owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)){listening=true;voice.listen()}}
 val notification=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){alerts=it}
 DisposableEffect(owner){val o=LifecycleEventObserver{_,e->when(e){Lifecycle.Event.ON_RESUME->resumed=true;Lifecycle.Event.ON_PAUSE->{resumed=false;voice.cancel();listening=false;pending=null;input="";events=emptyList();showNotes=false};else->Unit}};owner.lifecycle.addObserver(o);onDispose{owner.lifecycle.removeObserver(o);voice.close()}}
 LaunchedEffect(alerts,resumed,discreet){while(alerts&&resumed&&!discreet){if(!allowed()){alerts=false;break};try{val next=FieldLifeAndroid.agenda(c).firstOrNull();if(next!=null&&FieldLifePolicy.near(System.currentTimeMillis(),next.start)&&lastAlert!=(next.id to next.start)){FieldLifeAndroid.notify(c);lastAlert=next.id to next.start}}catch(e:Exception){if(e is CancellationException)throw e;alerts=false};delay(60000)}}
 Text("Rotas, agenda e lembretes")
 if(discreet){Text("Conteúdo oculto. Desative discrição para utilizar.");LaunchedEffect(Unit){voice.cancel();listening=false;input="";pending=null;events=emptyList();showNotes=false;alerts=false};return}
 OutlinedTextField(input,{input=it;pending=null},label={Text("Comando ou destino")})
 Button({pending=FieldLifePolicy.parse(input);status=if(pending==null)"Comando não reconhecido" else "Revise e confirme"}){Text("Preparar comando")}
 OutlinedButton({if(c.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){listening=true;voice.listen()}else mic.launch(Manifest.permission.RECORD_AUDIO)},enabled=!listening){Text("Ouvir comando (reconhecedor pode usar internet)")}
 if(listening)OutlinedButton({voice.cancel();listening=false}){Text("Cancelar escuta")}
 pending?.let{cmd->Text("Confirmar: $input");Button({pending=null;when(cmd){is LifeCommand.Route->try{FieldLifeAndroid.route(c,cmd.destination,false)}catch(_:Exception){status="Mapa indisponível"};is LifeCommand.Note->scope.launch{try{dao.insert(FieldNote(text=cmd.text,created=System.currentTimeMillis()));status="Lembrete salvo"}catch(e:Exception){if(e is CancellationException)throw e;status="Falha ao salvar"}};LifeCommand.Agenda->if(allowed())read()else calendar.launch(Manifest.permission.READ_CALENDAR);LifeCommand.Notes->showNotes=true}}){Text("Confirmar")};if(cmd is LifeCommand.Route)OutlinedButton({pending=null;try{FieldLifeAndroid.route(c,cmd.destination,true)}catch(_:Exception){status="Waze indisponível"}}){Text("Confirmar e abrir Waze")};OutlinedButton({pending=null}){Text("Descartar")}}
 Text(status)
 if(allowed())events.forEach{Text("${DateFormat.getDateTimeInstance().format(Date(it.start))} — ${it.title}")}
 if(allowed()&&events.isNotEmpty())OutlinedButton({voice.speak("Próximo compromisso às "+DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(events.first().start)))}){Text("Ouvir horário do próximo compromisso")}
 if(showNotes)notes.forEach{n->Text(n.text);OutlinedButton({scope.launch{dao.delete(n)}}){Text("Excluir lembrete")}}
 Text("Alertas temporais: somente com tela ativa; não usam GPS.")
 OutlinedButton({if(alerts){alerts=false;c.getSystemService(android.app.NotificationManager::class.java).cancel(501)}else if(!allowed()){status="Autorize calendário primeiro"}else if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)notification.launch(Manifest.permission.POST_NOTIFICATIONS)else alerts=true}){Text(if(alerts)"Desativar alertas" else "Autorizar alertas")}
}
