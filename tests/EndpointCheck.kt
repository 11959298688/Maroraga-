import com.mahoraga.ai.nexus.EndpointPolicy
fun main(){
 val endpoints=mapOf("ChatGPT" to "https://api.openai.com/v1/chat/completions", "DeepSeek" to "https://api.deepseek.com/chat/completions", "Grok" to "https://api.x.ai/v1/chat/completions", "Claude" to "https://api.anthropic.com/v1/messages", "Gemini" to "https://generativelanguage.googleapis.com/v1beta/models/test-model:generateContent")
 var count=0
 fun verify(expected:Boolean,provider:String,url:String,model:String="test-model"){check(EndpointPolicy.allows(provider,url,model)==expected);count++}
 for((name,url) in endpoints){
  verify(true,name,url)
  for(bad in listOf(url.replace("https:","http:"),url+"?x=1",url+"#x",url.replace("https://","https://user@"),url.replaceFirst(Regex("(?<=https://)[^/]+"),"example.invalid"),url.replaceFirst(Regex("(?<=https://)[^/]+"),"example.invalid:443"),url+"/",url.replace("https://","https://127.0.0.1/"))) verify(false,name,bad)
  for(other in endpoints.keys.filter{it!=name}) verify(false,other,url)
 }
 verify(false,"Unknown",endpoints.values.first());verify(false,"Gemini",endpoints.getValue("Gemini"),"../test-model");verify(false,"Gemini",endpoints.getValue("Gemini"),"different")
 println("$count verificações de destino; nenhuma conexão de rede")
}
