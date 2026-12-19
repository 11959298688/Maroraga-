package com.mahoraga.ai.domain
enum class TaskKind { TEXT, IMAGE, VIDEO, CODE, RESEARCH }
data class Request(val text:String,val kind:TaskKind,val allowRemote:Boolean=false,val origem:com.mahoraga.ai.nexus.Origem=com.mahoraga.ai.nexus.Origem.DESCONHECIDA)
data class Answer(val text:String,val provider:String,val simulated:Boolean)
interface Provider { val name:String; val remote:Boolean; val paid:Boolean; val kinds:Set<TaskKind>; suspend fun answer(request:Request):Answer }
class OfflineProvider:Provider {
 override val name="Local (regras)"; override val remote=false; override val paid=false; override val kinds=setOf(TaskKind.TEXT)
 override suspend fun answer(request:Request)=Answer("Sem modelo conectado. Comando recebido para revisão local.",name,true)
}
class Nexus(private val providers:List<Provider>){
 suspend fun route(r:Request,economy:Boolean=true):Answer? {
  if(com.mahoraga.ai.nexus.RhPrivacyGate.blocked(r.text)) return Answer(com.mahoraga.ai.nexus.RhPrivacyGate.message,"Local",true)
  // Legacy router has no individual permit contract: local-only, no remote fallback.
  if(r.origem != com.mahoraga.ai.nexus.Origem.PUBLICA_REVISADA) return OfflineProvider().answer(r)
  for(p in providers.filter{r.kind in it.kinds && !it.remote && !it.paid}) {
   try{return p.answer(r)}catch(e:kotlinx.coroutines.CancellationException){throw e}catch(e:Exception){continue}
  };return null
 }
 companion object {val planned=listOf("OpenAI","Claude","Gemini","DeepSeek","Grok","Local")}
}
