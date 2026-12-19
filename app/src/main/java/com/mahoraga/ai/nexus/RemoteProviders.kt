package com.mahoraga.ai.nexus
import org.json.JSONObject
import org.json.JSONArray
import java.net.URL
import javax.net.ssl.HttpsURLConnection

abstract class RemoteProvider(override val nome:String,private val endpoint:String,private val model:String,private val vault:KeyVault):IAProvider {
 init { require(EndpointPolicy.allows(nome,endpoint,model)) { "Destino não autorizado" } }
 override val remoto=true; override val custo=Custo.DESCONHECIDO
 override val tipos=setOf(Tipo.TEXTO,Tipo.CODIGO)
 override fun disponivel()=model.isNotBlank() && runCatching{!vault.read(nome).isNullOrBlank()}.getOrDefault(false)
 protected open fun headers(key:String)=mapOf("Authorization" to "Bearer $key")
 protected open fun body(text:String)=JSONObject().put("model",model).put("messages",JSONArray().put(JSONObject().put("role","user").put("content",text))).put("max_tokens",512)
 protected open fun parse(json:JSONObject)=json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
 override suspend fun responder(pedido:Pedido):Resposta=run {
  require(EndpointPolicy.allows(nome,endpoint,model)) { "Destino não autorizado" }
  require(pedido.origem==Origem.PUBLICA_REVISADA && pedido.autorizaRede && pedido.autorizaCusto && pedido.tipo in tipos && pedido.texto.length<=16000)
  require(!RhPrivacyGate.blocked(pedido.texto) && pedido.anexos.isEmpty()) { "Conteúdo restrito" }
  require(pedido.reviewPermit?.consume(pedido,nome,model)==true) { "Confirmação individual ausente ou consumida" }
  val key=vault.read(nome)?:error("Chave ausente")
  val conn=URL(endpoint).openConnection() as HttpsURLConnection
  cancelableTransport({conn.disconnect()}) {conn.instanceFollowRedirects=false;conn.connectTimeout=10000;conn.readTimeout=25000;conn.requestMethod="POST";conn.doOutput=true;conn.setRequestProperty("Content-Type","application/json");headers(key).forEach{(k,v)->conn.setRequestProperty(k,v)};conn.outputStream.use{it.write(body(pedido.texto).toString().toByteArray(Charsets.UTF_8))};val status=conn.responseCode;if(status !in 200..299)throw ProviderHttpFailure(status);val result=conn.inputStream.bufferedReader().use{r->val out=StringBuilder();val buf=CharArray(4096);while(true){val n=r.read(buf);if(n<0)break;check(out.length+n<=262144);out.append(buf,0,n)};out.toString()};Resposta(parse(JSONObject(result)),nome)
  }
 }
}
class ChatGPTProvider(model:String,v:KeyVault):RemoteProvider("ChatGPT","https://api.openai.com/v1/chat/completions",model,v)
class DeepSeekProvider(model:String,v:KeyVault):RemoteProvider("DeepSeek","https://api.deepseek.com/chat/completions",model,v)
class GrokProvider(model:String,v:KeyVault):RemoteProvider("Grok","https://api.x.ai/v1/chat/completions",model,v)
class ClaudeProvider(private val model:String,v:KeyVault):RemoteProvider("Claude","https://api.anthropic.com/v1/messages",model,v){
 override fun headers(key:String)=mapOf("x-api-key" to key,"anthropic-version" to "2023-06-01")
 override fun body(text:String)=JSONObject().put("model",model).put("max_tokens",512).put("messages",JSONArray().put(JSONObject().put("role","user").put("content",text)))
 override fun parse(json:JSONObject)=json.getJSONArray("content").let{a->(0 until a.length()).map{a.getJSONObject(it)}.filter{it.optString("type")=="text"}.joinToString("\n"){it.getString("text")}}
}
class GeminiProvider(model:String,v:KeyVault):RemoteProvider("Gemini","https://generativelanguage.googleapis.com/v1beta/models/${model.also{require(it.matches(Regex("[A-Za-z0-9._-]+")))}}:generateContent",model,v){
 override fun headers(key:String)=mapOf("x-goog-api-key" to key)
 override fun body(text:String)=JSONObject().put("contents",JSONArray().put(JSONObject().put("parts",JSONArray().put(JSONObject().put("text",text))))).put("generationConfig",JSONObject().put("maxOutputTokens",512))
 override fun parse(json:JSONObject)=json.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").let{a->(0 until a.length()).map{a.getJSONObject(it).optString("text")}.joinToString("\n")}
}
