package com.mahoraga.ai.ui
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mahoraga.ai.data.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.launch
private val ouro=Color(0xFFD4AF37)
private val ciano=Color(0xFF00E5FF)
@Composable fun ResearchScreen(onNexus:()->Unit){
 var query by remember { mutableStateOf("") }; var shown by remember { mutableStateOf(false) }; val uri=LocalUriHandler.current
 Text("PESQUISA • NEXUS",color=ouro)
 OutlinedTextField(query,{query=it;shown=false},label={Text("Tema da pesquisa")},modifier=Modifier.fillMaxWidth())
 Button({shown=true},enabled=query.isNotBlank()){Text("Preparar comparação local")}
 GlassPanel { Text("FONTES DISPONÍVEIS PARA CONSULTA",color=ciano); Text("ChatGPT • Claude • Gemini • Perplexity • arXiv • GitHub"); Text("Nenhuma consulta verificada nesta tela") }
 if(shown){GlassPanel { StatusBadge("MODELO ILUSTRATIVO"); listOf(listOf("Métrica","Proprietários","Open-source"),listOf("Licença","Variável","Verificar licença"),listOf("Hospedagem","Conforme serviço","Local ou remota"),listOf("Custo","Consultar preços","Depende da infraestrutura")).forEach{r->Row(Modifier.fillMaxWidth()){r.forEach{Text(it,Modifier.weight(1f).padding(4.dp))}};HorizontalDivider()} };GlassPanel{Text("RECOMENDAÇÃO MAHORAGA",color=ouro);Text("Compare licenças, privacidade e custos reais antes de escolher. Nenhuma síntese de IA foi executada.")} }
 Button(onNexus){Text("Abrir consulta NEXUS autorizada")}
 listOf("arXiv" to "https://arxiv.org/","GitHub" to "https://github.com/","FGV IBRE" to "https://portalibre.fgv.br/").forEach{(n,url)->TextButton({runCatching{uri.openUri(url)}}){Text("↗ $n — portal de pesquisa")}}
}
@Composable fun RoutineScreen(){
 val ctx=LocalContext.current;val dao=remember{EvolutionDatabase.open(ctx).rotina()};val tasks by dao.todos().collectAsStateWithLifecycle(initialValue=emptyList());val scope=rememberCoroutineScope();var title by remember{mutableStateOf("")};var time by remember{mutableStateOf("08:30")};var error by remember{mutableStateOf("")};var sorted by remember{mutableStateOf(false)}
 Text("ROTINA DO SENHOR LUCAS",color=ouro);Text("${LocalDate.now()} • ${tasks.count{it.concluida}}/${tasks.size} CONCLUÍDO")
 OutlinedTextField(title,{title=it},label={Text("Nova atividade")});OutlinedTextField(time,{time=it},label={Text("Horário de hoje HH:mm")})
 Row{Button({val parsed=runCatching{LocalTime.parse(time)}.getOrNull();if(parsed==null){error="Horário inválido"}else{val item=Rotina(UUID.randomUUID().toString(),title.trim(),LocalDate.now().atTime(parsed).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());scope.launch{dao.salvar(item)};title="";error=""}},enabled=title.isNotBlank()){Text("+ Adicionar")};TextButton({sorted=true}){Text("Ordenar horários")}}
 Text(error);Text("Sem notificações automáticas nesta tela. Horários não são alterados automaticamente.")
 (if(sorted)tasks.sortedBy{it.horario}else tasks).forEach{task->GlassPanel(Modifier.fillMaxWidth()){Text(Instant.ofEpochMilli(task.horario).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM HH:mm")),color=ouro);Row(verticalAlignment=Alignment.CenterVertically){Checkbox(task.concluida,{v->scope.launch{dao.salvar(task.copy(concluida=v))}});Text(task.titulo,Modifier.weight(1f));TextButton({scope.launch{dao.excluir(task.id)}}){Text("Excluir")}}}}
}
@Composable fun EvolutionScreen(){
 val ctx=LocalContext.current;val db=remember{EvolutionDatabase.open(ctx)};val procedures by db.procedimentoAprendido().todos().collectAsStateWithLifecycle(initialValue=emptyList());val errors by db.logErroCorrecao().todos().collectAsStateWithLifecycle(initialValue=emptyList());val real=procedures.filter{!it.simulado};val rate=if(real.isEmpty())null else real.count{it.sucesso}.toFloat()/real.size
 Text("PAINEL DE EVOLUÇÃO",color=ouro);Text("Taxa de procedimentos registrados • não mede inteligência")
 Box(Modifier.fillMaxWidth().height(200.dp),contentAlignment=Alignment.Center){Canvas(Modifier.size(190.dp)){drawCircle(ouro.copy(alpha=.25f),style=Stroke(5.dp.toPx()));if(rate!=null)drawArc(ciano,-90f,360f*rate,false,style=Stroke(5.dp.toPx()))};Column(horizontalAlignment=Alignment.CenterHorizontally){Text("${real.size} procedimentos reais");Text(rate?.let{"${(it*100).toInt()}% sucesso"}?:"Sem amostra")}}
 GlassPanel{Text("PROCEDIMENTOS APRENDIDOS • 7 DIAS",color=ouro);procedures.filter{it.atualizadoEm>=System.currentTimeMillis()-604800000L}.sortedByDescending{it.atualizadoEm}.forEach{Text("${it.nome} • ${if(it.simulado)"SIMULADO" else "REGISTRADO"}")};if(procedures.isEmpty())Text("Sem registros")}
 GlassPanel{Text("ERROS E CORREÇÕES",color=ouro);errors.sortedByDescending{it.data}.forEach{Text("${it.erro}: ${it.correcao} • ${if(it.simulado)"SIMULADO" else "REGISTRADO"}")};if(errors.isEmpty())Text("Sem registros")}
 Text("Sem evolução em segundo plano verificada.")
}
@Composable fun GhostScreen(onExit:()->Unit,onChat:()->Unit){
 Text("M. AI • MODO DISCRETO [ATIVO]",color=ouro)
 Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){MahoragaWheel(WheelState.IDLE,Modifier.size(180.dp),animated=false)}
 GlassPanel{Text("CONTEÚDO OCULTO NESTA TELA");Text("Nenhum dado pessoal exibido. Não protege outros aplicativos.")}
 Text("Voz desativada nesta tela • sem detecção automática de local público")
 Button(onChat){Text("Digitar comando — sair do modo discreto")};Button(onExit){Text("Desativar modo discreto")}
}
