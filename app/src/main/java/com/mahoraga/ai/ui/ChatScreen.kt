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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mahoraga.ai.service.VoiceService
import com.mahoraga.ai.nexus.*
import kotlinx.coroutines.*
private val chatGold=Color(0xFFD4AF37)
private val chatCyan=Color(0xFF00E5FF)
@Composable fun ChatScreen(onBack:()->Unit,vm:ChatViewModel=viewModel(),onNexus:()->Unit={},onRoutine:()->Unit={},onTools:()->Unit={},backLabel:String="‹ Início"){
 val ctx=LocalContext.current;val lifecycle=LocalLifecycleOwner.current.lifecycle
 val messages by vm.messages.collectAsStateWithLifecycle();val listening by VoiceService.listening.collectAsStateWithLifecycle();val result by VoiceService.chatResult.collectAsStateWithLifecycle();val status by VoiceService.status.collectAsStateWithLifecycle()
 var draft by remember{mutableStateOf("")};var error by remember{mutableStateOf("")};var requested by remember{mutableStateOf(false)}
 val scope=rememberCoroutineScope();var job by remember{mutableStateOf<Job?>(null)};var review by remember{mutableStateOf(false)};var cost by remember{mutableStateOf(false)};var connection by remember{mutableStateOf("Offline — regras locais")};var contextText by remember{mutableStateOf("")};var selectedContext by remember{mutableStateOf<String?>(null)}
 var localReview by remember{mutableStateOf<Pair<String,String>?>(null)};var localActive by remember{mutableStateOf(false)}
 var browserQuery by remember{mutableStateOf<String?>(null)}
 var speechStatus by remember{mutableStateOf("")};val speech=remember(ctx){LocalReplySpeech(ctx.applicationContext)}
 DisposableEffect(speech){onDispose{speech.close()}}
 val focus=remember{FocusRequester()};val list=rememberLazyListState()
 fun stop(){ctx.stopService(Intent(ctx,VoiceService::class.java));requested=false}
 fun start(){if(!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))return;error="";requested=true;runCatching{ctx.startForegroundService(Intent(ctx,VoiceService::class.java).setAction(VoiceService.CHAT))}.onFailure{requested=false;error="Voz indisponível. Digite sua mensagem."}}
 val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){if(it)start() else error="Microfone não autorizado. Use o teclado."}
 DisposableEffect(lifecycle){val observer=LifecycleEventObserver{_,event->if(event==Lifecycle.Event.ON_STOP){stop();speech.stop()}};lifecycle.addObserver(observer);onDispose{lifecycle.removeObserver(observer);stop()}}
 LaunchedEffect(result){result?.let{draft=it.phrase;review=false;cost=false;VoiceService.consumeChat()}}
 LaunchedEffect(messages.size,messages.lastOrNull()){if(messages.isNotEmpty())list.animateScrollToItem(messages.lastIndex)}
 var sendMode by remember{mutableStateOf(if(CoreSettings(ctx).model.isNotBlank()) "Online" else "Regras locais")}
 var menu by remember{mutableStateOf(false)}
 var contextEditor by remember{mutableStateOf(false)}
 var onlineReview by remember{mutableStateOf<Pair<String,String>?>(null)}
 val focusManager=androidx.compose.ui.platform.LocalFocusManager.current
 fun sendOnline(text:String,prior:String){
  val mode=ChatDispatch.decide(text,prior,review,cost)
  val request=if(mode==ChatDispatch.Mode.ONLINE)CoreDialogue.prepare(text,review,cost,prior) else null
  if(request==null){error=if(mode==ChatDispatch.Mode.BLOCKED) RhPrivacyGate.message else "Revise a mensagem e autorize o envio.";return}
  val settings=CoreSettings(ctx)
  val selectedProvider=settings.provider
  val selectedModel=settings.model
  if(selectedModel.isBlank()){error="Configure o modelo em NEXUS.";return}
  stop();contextText="";draft="";review=false;cost=false;error="";connection="Consultando provedor autorizado…"
  job=scope.launch{
   try{
    val provider=withContext(Dispatchers.IO){settings.adapter(KeyVault(ctx),selectedProvider,selectedModel)}
    if(!withContext(Dispatchers.IO){provider.disponivel()}){connection="Sem chave ou configuração";vm.voice(text,connection)}
    else{
     val p=request.copy(reviewPermit=ReviewPermit.issue(request,selectedProvider,selectedModel,android.os.SystemClock::elapsedRealtime))
     val response=provider.responder(p)
     connection=if(response.simulada) "Resposta simulada/local" else "Resposta API: ${response.provedor}"
     vm.voice(text,response.texto)
    }
   }catch(e:CancellationException){throw e}
   catch(e:Exception){connection=ConnectionStatus.describe(e);vm.voice(text,connection)}
   finally{job=null}
  }
 }
 fun send(){
  if(job!=null||draft.isBlank())return
  focusManager.clearFocus()
  stop()
  if(RhPrivacyGate.blocked(draft)||RhPrivacyGate.blocked(contextText)){error=RhPrivacyGate.message;return}
  when(sendMode){
   "Online" -> {review=false;cost=false;onlineReview=Pair(draft,contextText)}
   "Motor local" -> localReview=Pair(draft,contextText)
   else -> {
    if(ChatDispatch.decide(draft,contextText,false,false)!=ChatDispatch.Mode.LOCAL){error="Pedido bloqueado ou inválido";return}
    vm.send(draft);draft="";contextText="";error="";connection="Offline — regras locais"
   }
  }
 }
 Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding().imePadding().padding(horizontal=12.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
   TextButton(onClick={stop();onBack()}){Text(backLabel)}
   MahoragaWheel(if(listening)WheelState.LISTEN else if(job!=null)WheelState.THINK else WheelState.IDLE,Modifier.size(44.dp),animated=listening||job!=null)
   Column(Modifier.weight(1f).padding(start=8.dp)){
    Text("Mahoraga",style=MaterialTheme.typography.titleLarge,color=chatGold)
    Text(connection,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant,maxLines=2)
   }
   Box{
    TextButton(onClick={menu=true}){Text("⋮",style=MaterialTheme.typography.headlineSmall)}
    DropdownMenu(expanded=menu,onDismissRequest={menu=false}){
     DropdownMenuItem(text={Text("Configurar inteligência")},onClick={menu=false;stop();onNexus()},enabled=job==null)
     DropdownMenuItem(text={Text("Abrir rotina")},onClick={menu=false;stop();onRoutine()},enabled=job==null)
     DropdownMenuItem(text={Text("Ferramentas")},onClick={menu=false;stop();onTools()},enabled=job==null)
     DropdownMenuItem(text={Text("Contexto opcional")},onClick={menu=false;contextEditor=true},enabled=job==null)
     DropdownMenuItem(text={Text("Pesquisar no navegador")},onClick={menu=false;browserQuery=draft},enabled=job==null&&draft.isNotBlank())
     DropdownMenuItem(text={Text("Parar leitura")},onClick={menu=false;speech.stop();speechStatus="Leitura interrompida"})
    }
   }
  }
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
   var modes by remember{mutableStateOf(false)}
   Box{
    OutlinedButton(onClick={modes=true},enabled=job==null){Text(sendMode+" ▾")}
    DropdownMenu(expanded=modes,onDismissRequest={modes=false}){
     listOf("Regras locais","Online","Motor local").forEach{mode->DropdownMenuItem(text={Text(mode)},onClick={sendMode=mode;modes=false;review=false;cost=false;error=""})}
    }
   }
   if(contextText.isNotBlank()) TextButton(onClick={contextEditor=true},enabled=job==null){Text("Contexto")}
   if(job!=null){Spacer(Modifier.weight(1f));TextButton(onClick={job?.cancel();connection=if(localActive) "Consulta local cancelada; o serviço pode continuar" else "Cancelado; envio iniciado pode ter custo"}){Text("Cancelar")}}
  }
  HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
  LazyColumn(Modifier.weight(1f).fillMaxWidth(),state=list,verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(vertical=4.dp)){
   items(messages){message->ChatBubble(message,onContext={if(job==null)selectedContext=message.text},onSpeak={stop();speechStatus=speech.read(message.text)})}
   if(messages.size<=1&&job==null) item {
    Column(Modifier.fillMaxWidth().padding(top=8.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
     if(sendMode=="Regras locais"){
      Text("Modo offline: respostas limitadas a regras.",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
      OutlinedButton(onClick={stop();onNexus()},modifier=Modifier.fillMaxWidth()){Text("Configurar IA")}
     }
     Text("Atalhos",style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
      OutlinedButton(onClick={stop();onRoutine()},modifier=Modifier.weight(1f)){Text("Rotina")}
      OutlinedButton(onClick={stop();onTools()},modifier=Modifier.weight(1f)){Text("Ferramentas")}
     }
    }
   }
  }
  if(job!=null) LinearProgressIndicator(Modifier.fillMaxWidth())
  if(requested||listening) Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
   VoiceWaveComponent(listening,Modifier.width(56.dp).height(22.dp))
   Text(if(listening)"Escutando localmente…" else status,Modifier.weight(1f),style=MaterialTheme.typography.bodySmall)
   TextButton(onClick={stop()}){Text("Parar")}
  }
  if(speechStatus.isNotBlank())Text(speechStatus,style=MaterialTheme.typography.labelSmall)
  if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
  Surface(color=MaterialTheme.colorScheme.surface,shape=RoundedCornerShape(20.dp)){
   Row(Modifier.fillMaxWidth().padding(6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
    TextButton(onClick={if(listening||requested)stop() else if(ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)start() else permission.launch(Manifest.permission.RECORD_AUDIO)},enabled=job==null){Text(if(listening||requested)"Parar" else "Voz")}
    OutlinedTextField(draft,{draft=it.take(4000);review=false;cost=false},Modifier.weight(1f).focusRequester(focus),enabled=job==null,placeholder={Text("Mensagem")},maxLines=4)
    FilledIconButton(onClick={send()},enabled=draft.isNotBlank()&&job==null){Text("➤",modifier=Modifier.semantics{contentDescription="Enviar mensagem"})}
   }
  }
 }
 if(contextEditor) AlertDialog(onDismissRequest={contextEditor=false},title={Text("Contexto opcional")},text={
  Column(Modifier.verticalScroll(rememberScrollState())){
   Text("Adicione apenas informações públicas. Nenhum histórico é compartilhado automaticamente.")
   OutlinedTextField(contextText,{contextText=it.take(2000);review=false;cost=false},Modifier.fillMaxWidth(),label={Text("Contexto público")},maxLines=5)
   TextButton(onClick={contextText="";review=false;cost=false}){Text("Limpar contexto")}
  }
 },confirmButton={TextButton(onClick={contextEditor=false}){Text("Concluir")}})
 onlineReview?.let{candidate->
  AlertDialog(onDismissRequest={onlineReview=null;review=false;cost=false},title={Text("Enviar à IA online?")},text={
   Column(Modifier.heightIn(max=320.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
    Text("Provedor: "+CoreSettings(ctx).provider)
    Text(candidate.first)
    if(candidate.second.isNotBlank())Text("Contexto: "+candidate.second)
    Row(verticalAlignment=Alignment.CenterVertically){Checkbox(review,{review=it});Text("Confirmo que o texto é público, sem dados pessoais ou RH.")}
    Row(verticalAlignment=Alignment.CenterVertically){Checkbox(cost,{cost=it});Text("Autorizo eventual cobrança desta consulta.")}
   }
  },confirmButton={TextButton(enabled=review&&cost,onClick={onlineReview=null;sendOnline(candidate.first,candidate.second);review=false;cost=false}){Text("Enviar")}},dismissButton={TextButton(onClick={onlineReview=null;review=false;cost=false}){Text("Cancelar")}})
 }
 selectedContext?.let { candidate -> AlertDialog(onDismissRequest={selectedContext=null},title={Text("Revisar mensagem pública")},text={Column(Modifier.heightIn(max=240.dp).verticalScroll(rememberScrollState())){Text(candidate);Text("Adicionar apenas se não contiver dados pessoais ou RH. O envio exige nova autorização.")}},confirmButton={TextButton(onClick={val next=DialogueHistory.append(contextText,candidate,true);if(next==null)error="Contexto bloqueado ou acima do limite" else {contextText=next;review=false;cost=false;error=""};selectedContext=null}){Text("Adicionar")}},dismissButton={TextButton(onClick={selectedContext=null}){Text("Cancelar")}}) }
 browserQuery?.let { query -> AlertDialog(onDismissRequest={browserQuery=null},title={Text("Abrir Google no navegador")},text={Text("Consulta: $query\n\nConfirme que contém apenas informação pública. O navegador receberá somente esta consulta; o Mahoraga não lerá os resultados.")},confirmButton={TextButton(onClick={val url=BrowserSearch.prepare(query,true);browserQuery=null;if(url==null)error="Consulta bloqueada ou inválida" else {try{ctx.startActivity(Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE));error="Consulta encaminhada ao navegador; resultados não lidos."}catch(e:Exception){error="Não foi possível abrir o navegador."}}}){Text("Confirmar abertura")}},dismissButton={TextButton(onClick={browserQuery=null}){Text("Cancelar")}}) }
 localReview?.let { candidate ->
  AlertDialog(onDismissRequest={localReview=null},title={Text("Consultar motor local?")},text={Column(Modifier.heightIn(max=260.dp).verticalScroll(rememberScrollState())){
   Text("Mensagem: "+candidate.first)
   if(candidate.second.isNotBlank())Text("Contexto: "+candidate.second)
   Text("Use apenas um serviço confiável neste dispositivo. Ele pode registrar ou encaminhar texto; sua identidade e modelo não são atestados. Sem dados pessoais ou RH. Nenhuma API externa será chamada pelo aplicativo.")
  }},confirmButton={TextButton(onClick={
   localReview=null
   if(!LocalEngine.eligible(candidate.first,candidate.second,true)){error="Pedido local bloqueado ou inválido"}
   else{
    stop();draft="";contextText="";review=false;cost=false;error="";localActive=true;connection="Consultando motor local…"
    job=scope.launch{try{val r=LocalEngine.reply(candidate.first,candidate.second,true,KeyVault(ctx));connection=r.provedor;vm.voice(candidate.first,r.texto)}
     catch(e:CancellationException){throw e}
     catch(e:LocalEngine.LocalFailure){connection=e.explanation;vm.voice(candidate.first,connection)}
     catch(e:Exception){connection="Motor local indisponível, timeout ou erro de conexão. Verifique a instalação.";vm.voice(candidate.first,connection)}
     finally{localActive=false;job=null}}
   }
  }){Text("Autorizar consulta")}},dismissButton={TextButton(onClick={localReview=null}){Text("Cancelar")}})
 }

}
@Composable private fun ChatBubble(message:ChatMessage,onContext:()->Unit,onSpeak:()->Unit){
 val uri=LocalUriHandler.current
 var linkError by remember{mutableStateOf(false)}
 var actions by remember{mutableStateOf(false)}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=if(message.user)Arrangement.End else Arrangement.Start){
  Surface(modifier=Modifier.widthIn(max=480.dp).fillMaxWidth(.9f),shape=RoundedCornerShape(18.dp),color=if(message.user)MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface){
   Column(Modifier.padding(horizontal=14.dp,vertical=10.dp)){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
     Text(if(message.user)"Você" else "Mahoraga",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary,modifier=Modifier.weight(1f))
     Box{
      IconButton(onClick={actions=true}){Text("⋮",modifier=Modifier.semantics{contentDescription="Opções da mensagem"})}
      DropdownMenu(actions,{actions=false}){
       if(!message.user)DropdownMenuItem(text={Text("Ouvir resposta")},onClick={actions=false;onSpeak()})
       DropdownMenuItem(text={Text("Revisar para contexto")},onClick={actions=false;onContext()})
      }
     }
    }
    Text(message.text,style=MaterialTheme.typography.bodyLarge)
    message.sources.filter{ChatPolicy.sourceAllowed(it.url)}.forEach{source->TextButton(onClick={runCatching{uri.openUri(source.url)}.onFailure{linkError=true}}){Text(source.label,color=chatCyan)}}
    if(linkError)Text("Não foi possível abrir a fonte.")
   }
  }
 }
}
