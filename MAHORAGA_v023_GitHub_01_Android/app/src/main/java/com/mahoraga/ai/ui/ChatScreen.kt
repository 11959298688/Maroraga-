package com.mahoraga.ai.ui
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mahoraga.ai.service.VoiceService
private val chatGold=Color(0xFFD4AF37)
private val chatCyan=Color(0xFF00E5FF)
@Composable fun ChatScreen(onBack:()->Unit,vm:ChatViewModel=viewModel()){
 val ctx=LocalContext.current;val lifecycle=LocalLifecycleOwner.current.lifecycle
 val messages by vm.messages.collectAsStateWithLifecycle();val listening by VoiceService.listening.collectAsStateWithLifecycle();val result by VoiceService.chatResult.collectAsStateWithLifecycle();val status by VoiceService.status.collectAsStateWithLifecycle()
 var draft by remember{mutableStateOf("")};var error by remember{mutableStateOf("")};var requested by remember{mutableStateOf(false)}
 val focus=remember{FocusRequester()};val list=rememberLazyListState()
 fun stop(){ctx.stopService(Intent(ctx,VoiceService::class.java));requested=false}
 fun start(){if(!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))return;error="";requested=true;runCatching{ctx.startForegroundService(Intent(ctx,VoiceService::class.java).setAction(VoiceService.CHAT))}.onFailure{requested=false;error="Voz indisponível. Digite sua mensagem."}}
 val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){if(it)start() else error="Microfone não autorizado. Use o teclado."}
 DisposableEffect(lifecycle){val observer=LifecycleEventObserver{_,event->if(event==Lifecycle.Event.ON_STOP)stop()};lifecycle.addObserver(observer);onDispose{lifecycle.removeObserver(observer);stop()}}
 LaunchedEffect(result){result?.let{vm.voice(it.phrase,it.reply);VoiceService.consumeChat()}}
 LaunchedEffect(messages.size,messages.lastOrNull()){if(messages.isNotEmpty())list.animateScrollToItem(messages.lastIndex)}
 Column(Modifier.fillMaxSize().background(Color(0xFF0A0C10)).systemBarsPadding().imePadding().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){TextButton(onClick={stop();onBack()}){Text("‹ Voltar")};Column(Modifier.weight(1f)){Text("MAHORAGA AI",color=chatGold);Text("SESSÃO DE DIÁLOGO",style=MaterialTheme.typography.labelSmall)};StatusBadge("LOCAL",chatCyan)}
 Text("Adaptação: não verificada • rede não consultada",style=MaterialTheme.typography.labelSmall,color=Color.LightGray)
 HorizontalDivider(color=chatGold.copy(alpha=.4f))
 LazyColumn(Modifier.weight(1f).fillMaxWidth(),state=list,verticalArrangement=Arrangement.spacedBy(12.dp)){items(messages){message->ChatBubble(message)}}
 GlassPanel(Modifier.fillMaxWidth()){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){VoiceWaveComponent(listening,Modifier.weight(1f).height(38.dp));MahoragaWheel(if(listening)WheelState.LISTEN else WheelState.IDLE,Modifier.size(80.dp),animated=listening);VoiceWaveComponent(listening,Modifier.weight(1f).height(38.dp))}
 Text(if(listening)"ESCUTANDO... VOZ ATIVA" else "VOZ • SOB DEMANDA",color=chatGold,modifier=Modifier.align(Alignment.CenterHorizontally))
 if(requested){Text(status,style=MaterialTheme.typography.labelSmall);TextButton(onClick={stop()}){Text("Encerrar voz")}}
 }
 if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 TextButton(onClick={if(listening||requested)stop() else if(ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)start() else permission.launch(Manifest.permission.RECORD_AUDIO)}){Text(if(listening)"Parar" else "Mic")}
 OutlinedTextField(draft,{draft=it.take(4000)},Modifier.weight(1f).focusRequester(focus),placeholder={Text("Fale ou digite...")},maxLines=3)
 TextButton(onClick={focus.requestFocus()}){Text("⌨")};TextButton(onClick={vm.send(draft);draft=""},enabled=draft.isNotBlank()){Text("➤",color=chatGold)}
 }
 }
}
@Composable private fun ChatBubble(message:ChatMessage){val uri=LocalUriHandler.current;var linkError by remember{mutableStateOf(false)};Row(Modifier.fillMaxWidth(),horizontalArrangement=if(message.user)Arrangement.End else Arrangement.Start){Column(Modifier.fillMaxWidth(.88f).background(Color(0xFF18232C).copy(alpha=.85f),RoundedCornerShape(14.dp)).border(1.dp,Brush.linearGradient(listOf(chatGold.copy(alpha=.6f),if(message.user)Color.Gray else chatCyan.copy(alpha=.65f))),RoundedCornerShape(14.dp)).padding(12.dp)){Text(message.text);message.sources.filter{ChatPolicy.sourceAllowed(it.url)}.forEach{source->TextButton(onClick={runCatching{uri.openUri(source.url)}.onFailure{linkError=true}}){Text(source.label,color=chatCyan)}};if(linkError)Text("Não foi possível abrir a fonte.")}}}
