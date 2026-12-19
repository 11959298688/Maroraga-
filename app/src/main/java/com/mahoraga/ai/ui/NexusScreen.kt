package com.mahoraga.ai.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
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
 Text("Motor local — llama.cpp (mesmo dispositivo)")
 Text("127.0.0.1:8080 • modelo mahoraga • instalação manual")
 OutlinedTextField(localToken,{localToken=it.take(128)},label={Text("Token do serviço local")},visualTransformation=PasswordVisualTransformation(),enabled=!localBusy)
 Button(onClick={val t=localToken;localToken="";localBusy=true;scope.launch{try{localStatus=withContext(Dispatchers.IO){runCatching{vault.save(LocalEngine.vaultName,t);"Token salvo; conexão ainda não verificada"}.getOrDefault("Falha ao salvar token")}}finally{localBusy=false}}},enabled=!localBusy&&LocalEngine.validToken(localToken)){Text("Salvar token local")}
 TextButton(onClick={localBusy=true;scope.launch{try{localStatus=withContext(Dispatchers.IO){runCatching{vault.remove(LocalEngine.vaultName);"Token removido"}.getOrDefault("Falha ao remover token")}}finally{localBusy=false}}},enabled=!localBusy){Text("Revogar token local")}
 Text(localStatus)
 Text("NEXUS — provedores experimentais")
 listOf("ChatGPT","Claude","Gemini","DeepSeek","Grok").forEach{n->TextButton(onClick={provider=n;key="";model="";remote=false;paid=false},enabled=!busy){Text(if(n==provider) "• $n" else n)}}
 OutlinedTextField(model,{model=it;remote=false;paid=false},label={Text("ID oficial do modelo")},enabled=!busy)
 Button(onClick={settings.save(provider,model);result="Configuração salva para o chat"},enabled=!busy&&model.isNotBlank()){Text("Usar no chat principal")}
 OutlinedTextField(key,{key=it},label={Text("Chave API")},visualTransformation=PasswordVisualTransformation(),enabled=!busy)
 Button(onClick={val n=provider;val k=key;key="";scope.launch{result=withContext(Dispatchers.IO){runCatching{vault.save(n,k);"Chave salva"}.getOrDefault("Falha ao salvar chave")}}},enabled=!busy&&key.isNotBlank()){Text("Salvar chave")}
 TextButton(onClick={val n=provider;scope.launch{result=withContext(Dispatchers.IO){runCatching{vault.remove(n);"Chave removida"}.getOrDefault("Falha ao remover")}}},enabled=!busy){Text("Remover chave")}
 Tipo.entries.forEach{t->TextButton(onClick={tipo=t;remote=false;paid=false},enabled=!busy){Text(if(t==tipo) "• ${t.name}" else t.name)}}
 OutlinedTextField(prompt,{prompt=it;remote=false;paid=false},label={Text("Pedido (não inclua dados privados)")},enabled=!busy)
 Row{Checkbox(economy,{economy=it;remote=false;paid=false},enabled=!busy);Text("Modo econômico (bloqueia custo desconhecido)")}
 Row{Checkbox(remote,{remote=it},enabled=!busy);Text("Confirmo que este texto é público, sem dados pessoais ou RH, e autorizo envio")}
 Row{Checkbox(paid,{paid=it},enabled=!busy);Text("Aceito possível cobrança da API")}
 Button(enabled=!busy&&prompt.isNotBlank(),onClick={val n=provider;val m=model;val draft=Pedido(prompt,tipo,remote,paid,origem=if(remote) Origem.PUBLICA_REVISADA else Origem.DESCONHECIDA);val p=draft.copy(reviewPermit=ReviewPermit.issue(draft,n,m,android.os.SystemClock::elapsedRealtime));val e=economy;remote=false;paid=false;busy=true;scope.launch{try{result=withContext(Dispatchers.IO){val list=if(m.isBlank()) emptyList() else listOf(when(n){"Claude"->ClaudeProvider(m,vault);"Gemini"->GeminiProvider(m,vault);"DeepSeek"->DeepSeekProvider(m,vault);"Grok"->GrokProvider(m,vault);else->ChatGPTProvider(m,vault)});val a=NexusRouter(list).route(p,e,n);"${a.provedor} — ${if(a.simulada) "fallback sem IA" else "resposta API"}\n${a.texto}"}}catch(ex:kotlinx.coroutines.CancellationException){throw ex}catch(ex:Exception){result="Configuração inválida ou indisponível"}finally{busy=false}}}){Text("Consultar")}
 Text(result)
}
