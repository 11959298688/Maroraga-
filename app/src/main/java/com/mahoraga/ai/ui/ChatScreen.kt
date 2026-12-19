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
import com.mahoraga.ai.nexus.*
import kotlinx.coroutines.*
private val chatGold=Color(0xFFD4AF37)
private val chatCyan=Color(0xFF00E5FF)
@Composable fun ChatScreen(onBack:()->Unit,vm:ChatViewModel=viewModel()){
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
 Column(Modifier.fillMaxSize().background(Color(0xFF0A0C10)).systemBarsPadding().imePadding().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){TextButton(onClick={stop();onBack()}){Text("‹ Voltar")};Column(Modifier.weight(1f)){Text("MAHORAGA AI",color=chatGold);Text("SESSÃO DE DIÁLOGO",style=MaterialTheme.typography.labelSmall)};StatusBadge(if(job!=null) "CONSULTANDO" else "CHAT",chatCyan)}
 Row{TextButton(onClick={speech.stop();speechStatus="Leitura interrompida"}){Text("Parar leitura")};Text(speechStatus,style=MaterialTheme.typography.labelSmall)}
 Text(connection,style=MaterialTheme.typography.labelSmall,color=Color.LightGray)
 HorizontalDivider(color=chatGold.copy(alpha=.4f))
 LazyColumn(Modifier.weight(1f).fillMaxWidth(),state=list,verticalArrangement=Arrangement.spacedBy(12.dp)){items(messages){message->ChatBubble(message,onContext={if(job==null)selectedContext=message.text},onSpeak={stop();speechStatus=speech.read(message.text)})}}
 GlassPanel(Modifier.fillMaxWidth()){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){VoiceWaveComponent(listening,Modifier.weight(1f).height(38.dp));MahoragaWheel(if(listening)WheelState.LISTEN else WheelState.IDLE,Modifier.size(80.dp),animated=listening);VoiceWaveComponent(listening,Modifier.weight(1f).height(38.dp))}
 Text(if(listening)"ESCUTANDO... VOZ LOCAL" else "VOZ LOCAL • SOB DEMANDA",color=chatGold,modifier=Modifier.align(Alignment.CenterHorizontally))
 if(requested){Text(status,style=MaterialTheme.typography.labelSmall);TextButton(onClick={stop()}){Text("Encerrar voz")}}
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
 TextButton(onClick={localReview=Pair(draft,contextText)},enabled=job==null&&draft.isNotBlank()){Text("Enviar ao motor local")}
 TextButton(onClick={browserQuery=draft},enabled=job==null&&draft.isNotBlank()){Text("Pesquisar texto no Google (navegador)")}
 TextButton(onClick={contextText="";review=false;cost=false},enabled=job==null&&contextText.isNotEmpty()){Text("Limpar contexto")}
 OutlinedTextField(contextText,{contextText=it.take(2000);review=false;cost=false},Modifier.fillMaxWidth(),enabled=job==null,label={Text("Contexto público opcional (revise antes de enviar)")},maxLines=2)
 Row{Checkbox(review,{review=it},enabled=job==null);Text("Texto público revisado, autorizo envio")};Row{Checkbox(cost,{cost=it},enabled=job==null);Text("Autorizo possível cobrança desta consulta")};if(job!=null)TextButton(onClick={job?.cancel();connection=if(localActive) "Consulta local cancelada; o serviço pode continuar processando" else "Cancelado; envio já iniciado pode ter custo"}){Text("Cancelar")}
 if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error)
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
 TextButton(onClick={if(listening||requested)stop() else if(ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)start() else permission.launch(Manifest.permission.RECORD_AUDIO)},enabled=job==null){Text(if(listening)"Parar" else "Mic")}
 OutlinedTextField(draft,{draft=it.take(4000);review=false;cost=false},Modifier.weight(1f).focusRequester(focus),enabled=job==null,placeholder={Text("Fale ou digite...")},maxLines=3)
 TextButton(onClick={focus.requestFocus()}){Text("⌨")};TextButton(onClick={val text=draft;val mode=ChatDispatch.decide(text,contextText,review,cost);val request=if(mode==ChatDispatch.Mode.ONLINE)CoreDialogue.prepare(text,review,cost,contextText) else null;if(mode==ChatDispatch.Mode.BLOCKED){error=RhPrivacyGate.message;review=false;cost=false}else if(mode==ChatDispatch.Mode.LOCAL){contextText="";draft="";error="";vm.send(text);connection="Offline — regras locais"}else if(request==null){error="Consulta não enviada. Revise o texto e as duas autorizações."}else{contextText="";draft="";review=false;cost=false;error="";connection="Consultando provedor autorizado…";job=scope.launch{try{val settings=CoreSettings(ctx);val selectedProvider=settings.provider;val selectedModel=settings.model;val provider=withContext(Dispatchers.IO){if(selectedModel.isBlank()) null else settings.adapter(KeyVault(ctx),selectedProvider,selectedModel)};if(provider==null || !withContext(Dispatchers.IO){provider.disponivel()}){connection="Sem chave ou configuração";vm.voice(text,connection)}else{val p=request.copy(reviewPermit=ReviewPermit.issue(request,selectedProvider,selectedModel,android.os.SystemClock::elapsedRealtime));val response=provider.responder(p);connection=if(response.simulada) "Resposta simulada/local" else "Resposta API: ${response.provedor}";vm.voice(text,response.texto)}}catch(e:CancellationException){throw e}catch(e:Exception){connection=ConnectionStatus.describe(e);vm.voice(text,connection)}finally{job=null}}}},enabled=draft.isNotBlank()&&job==null){Text("➤",color=chatGold)}
 }
 }
}
@Composable private fun ChatBubble(message:ChatMessage,onContext:()->Unit,onSpeak:()->Unit){val uri=LocalUriHandler.current;var linkError by remember{mutableStateOf(false)};Row(Modifier.fillMaxWidth(),horizontalArrangement=if(message.user)Arrangement.End else Arrangement.Start){Column(Modifier.fillMaxWidth(.88f).background(Color(0xFF18232C).copy(alpha=.85f),RoundedCornerShape(14.dp)).border(1.dp,Brush.linearGradient(listOf(chatGold.copy(alpha=.6f),if(message.user)Color.Gray else chatCyan.copy(alpha=.65f))),RoundedCornerShape(14.dp)).padding(12.dp)){Text(message.text);if(!message.user)TextButton(onClick=onSpeak){Text("Ouvir resposta")};TextButton(onClick=onContext){Text("Revisar para contexto")};message.sources.filter{ChatPolicy.sourceAllowed(it.url)}.forEach{source->TextButton(onClick={runCatching{uri.openUri(source.url)}.onFailure{linkError=true}}){Text(source.label,color=chatCyan)}};if(linkError)Text("Não foi possível abrir a fonte.")}}}
