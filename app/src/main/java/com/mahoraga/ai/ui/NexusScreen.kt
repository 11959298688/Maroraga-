package com.mahoraga.ai.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.mahoraga.ai.nexus.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
@Composable fun NexusScreen(){
 val context=LocalContext.current;val vault=remember{KeyVault(context)};val scope=rememberCoroutineScope()
 val settings=remember{CoreSettings(context)};var provider by remember{mutableStateOf(settings.provider)};var model by remember{mutableStateOf(settings.model)};var key by remember{mutableStateOf("")};var prompt by remember{mutableStateOf("")};var remote by remember{mutableStateOf(false)};var paid by remember{mutableStateOf(false)};var economy by remember{mutableStateOf(true)};var busy by remember{mutableStateOf(false)};var result by remember{mutableStateOf("")};var tipo by remember{mutableStateOf(Tipo.TEXTO)}
 var localToken by remember{mutableStateOf("")}
 var localBusy by remember{mutableStateOf(false)}
 var localStatus by remember{mutableStateOf("")}
 var localExpanded by remember{mutableStateOf(false)}
 var testExpanded by remember{mutableStateOf(false)}
 GlassPanel(Modifier.fillMaxWidth()){
  Text("Central de inteligência",style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.primary)
  Text("Configure um provedor. A interface não confirma conexão até receber uma resposta real.")
 }
 GlassPanel(Modifier.fillMaxWidth()){
 Text("Provedor online",style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.primary)
 Text("Escolha um serviço e configure seu modelo e chave. Salvar não comprova conexão. Nenhuma API é chamada automaticamente.",style=MaterialTheme.typography.bodySmall)
 listOf("Gemini","ChatGPT","Claude","DeepSeek","Grok").chunked(2).forEach{pair->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){pair.forEach{n->FilterChip(selected=n==provider,onClick={if(n!=provider){provider=n;key="";model="";remote=false;paid=false;result=""}},enabled=!busy,label={Text(n)},modifier=Modifier.weight(1f))};if(pair.size==1)Spacer(Modifier.weight(1f))}}
 OutlinedTextField(model,{model=it;remote=false;paid=false},label={Text("ID oficial do modelo")},modifier=Modifier.fillMaxWidth(),enabled=!busy)
 Button(onClick={settings.save(provider,model);result="Configuração salva para o chat"},enabled=!busy&&model.isNotBlank()){Text("Salvar modelo para o chat")}
 OutlinedTextField(key,{key=it},label={Text("Chave API")},modifier=Modifier.fillMaxWidth(),visualTransformation=PasswordVisualTransformation(),enabled=!busy)
 Button(onClick={val n=provider;val k=key;key="";scope.launch{result=withContext(Dispatchers.IO){runCatching{vault.save(n,k);"Chave salva"}.getOrDefault("Falha ao salvar chave")}}},enabled=!busy&&key.isNotBlank()){Text("Salvar chave")}
 TextButton(onClick={val n=provider;scope.launch{result=withContext(Dispatchers.IO){runCatching{vault.remove(n);"Chave removida"}.getOrDefault("Falha ao remover")}}},enabled=!busy){Text("Remover chave")}
 }
 GlassPanel(Modifier.fillMaxWidth()){
 TextButton(onClick={testExpanded=!testExpanded},enabled=!busy,modifier=Modifier.fillMaxWidth()){Text(if(testExpanded)"Ocultar consulta de teste" else "Consulta de teste (avançado)")}
 if(testExpanded){
 Text("Consulta de teste",style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.primary)
 Text("Use somente texto público e autorize o envio e eventual custo.",style=MaterialTheme.typography.bodySmall)
 Tipo.entries.chunked(2).forEach{pair->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){pair.forEach{t->FilterChip(selected=t==tipo,onClick={tipo=t;remote=false;paid=false},enabled=!busy,label={Text(t.name)},modifier=Modifier.weight(1f))};if(pair.size==1)Spacer(Modifier.weight(1f))}}
 OutlinedTextField(prompt,{prompt=it;remote=false;paid=false},label={Text("Pedido (não inclua dados privados)")},modifier=Modifier.fillMaxWidth(),enabled=!busy)
 Row(verticalAlignment=Alignment.CenterVertically){Checkbox(economy,{economy=it;remote=false;paid=false},enabled=!busy);Text("Modo econômico (bloqueia custo desconhecido)")}
 Row(verticalAlignment=Alignment.CenterVertically){Checkbox(remote,{remote=it},enabled=!busy);Text("Confirmo que este texto é público, sem dados pessoais ou RH, e autorizo envio")}
 Row(verticalAlignment=Alignment.CenterVertically){Checkbox(paid,{paid=it},enabled=!busy);Text("Aceito possível cobrança da API")}
 Button(enabled=!busy&&prompt.isNotBlank()&&model.isNotBlank()&&remote&&paid,onClick={val n=provider;val m=model;val draft=Pedido(prompt,tipo,remote,paid,origem=if(remote) Origem.PUBLICA_REVISADA else Origem.DESCONHECIDA);val p=draft.copy(reviewPermit=ReviewPermit.issue(draft,n,m,android.os.SystemClock::elapsedRealtime));val e=economy;remote=false;paid=false;busy=true;scope.launch{try{result=withContext(Dispatchers.IO){val list=if(m.isBlank()) emptyList() else listOf(when(n){"Claude"->ClaudeProvider(m,vault);"Gemini"->GeminiProvider(m,vault);"DeepSeek"->DeepSeekProvider(m,vault);"Grok"->GrokProvider(m,vault);else->ChatGPTProvider(m,vault)});val a=NexusRouter(list).route(p,e,n);"${a.provedor} — ${if(a.simulada) "fallback sem IA" else "resposta API"}\n${a.texto}"}}catch(ex:kotlinx.coroutines.CancellationException){throw ex}catch(ex:Exception){result="Configuração inválida ou indisponível"}finally{busy=false}}}){Text("Consultar")}
 if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
 }
 if(result.isNotBlank()) Text(result)
 }
 GlassPanel(Modifier.fillMaxWidth()){
  TextButton(onClick={localExpanded=!localExpanded},modifier=Modifier.fillMaxWidth()){Text(if(localExpanded)"Ocultar motor local" else "Configurar motor local (avançado)")}
  if(localExpanded){
 Text("Motor local — llama.cpp",style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.primary)
 Text("Requer um motor instalado neste dispositivo. Se você ainda não instalou, deixe o token em branco.",style=MaterialTheme.typography.bodySmall)
 Text("127.0.0.1:8080 • modelo mahoraga • instalação manual")
 OutlinedTextField(localToken,{localToken=it.take(128)},label={Text("Token do serviço local")},modifier=Modifier.fillMaxWidth(),visualTransformation=PasswordVisualTransformation(),enabled=!localBusy)
 Button(onClick={val t=localToken;localToken="";localBusy=true;scope.launch{try{localStatus=withContext(Dispatchers.IO){runCatching{vault.save(LocalEngine.vaultName,t);"Token salvo; conexão ainda não verificada"}.getOrDefault("Falha ao salvar token")}}finally{localBusy=false}}},enabled=!localBusy&&LocalEngine.validToken(localToken)){Text("Salvar token local")}
 TextButton(onClick={localBusy=true;scope.launch{try{localStatus=withContext(Dispatchers.IO){runCatching{vault.remove(LocalEngine.vaultName);"Token removido"}.getOrDefault("Falha ao remover token")}}finally{localBusy=false}}},enabled=!localBusy){Text("Revogar token local")}
 if(localStatus.isNotBlank())Text(localStatus)

  }
 }
}
