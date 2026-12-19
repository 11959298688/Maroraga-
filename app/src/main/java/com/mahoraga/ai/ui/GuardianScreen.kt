package com.mahoraga.ai.ui
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.mahoraga.ai.domain.*
import kotlinx.coroutines.*
@Composable fun GuardianScreen(){
 val context=LocalContext.current;val scanner=remember{GuardianAndroid(context)};val scope=rememberCoroutineScope()
 var report by remember{mutableStateOf("Nenhuma análise realizada")};var first by remember{mutableStateOf<AmostraBateria?>(null)};var busy by remember{mutableStateOf(false)}
 Text("GUARDIAN — análise local, somente leitura")
 Text("Visibilidade limitada pelo Android. Alertas não comprovam malware.")
 Button(enabled=!busy,onClick={busy=true;scope.launch{try{report=withContext(Dispatchers.IO){val apps=scanner.appsVisiveis();"Apps visíveis: ${apps.size}\n"+apps.mapNotNull{a->val alerts=GuardianAssessment.avaliar(a);if(alerts.isEmpty())null else a.pacote+": "+alerts.joinToString { it.mensagem }}.joinToString("\n")}}catch(e:CancellationException){throw e}catch(e:Exception){report="Não foi possível consultar os apps"}finally{busy=false}}}){Text("Analisar apps visíveis")}
 Button(onClick={val now=scanner.bateria();val old=first;if(now==null){report="Bateria indisponível"}else if(old==null || now.carregando){first=now;report="Amostra inicial: ${now.nivel}%"}else{val rate=GuardianAssessment.quedaPorHora(old.nivel,now.nivel,(now.tempo-old.tempo)/60000,old.carregando||now.carregando);report=if(rate==null)"Amostras insuficientes ou carregamento" else "Queda estimada do aparelho: %.1f pontos percentuais/h".format(rate);if(rate!=null)first=now}}){Text("Medir bateria (intervalo mínimo 15 min)")}
 Button(onClick={report=GuardianAssessment.avaliar(SinaisApp("fixture.inofensivo",Origem.DESCONHECIDA,setOf("android.permission.CAMERA"),30.0)).joinToString("\n"){it.mensagem}}){Text("Simular sinais de risco")}
 Text(report)
}
