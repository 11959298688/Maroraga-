import com.mahoraga.ai.domain.*
import com.mahoraga.ai.nexus.Origem
import kotlinx.coroutines.runBlocking
fun main() = runBlocking {
 var calls=0
 val remote=object:Provider {
  override val name="Mock remote"; override val remote=true; override val paid=false; override val kinds=TaskKind.entries.toSet()
  override suspend fun answer(request:Request):Answer { calls++; error("remote must not run") }
 }
 val router=Nexus(listOf(remote,OfflineProvider()))
 var n=0
 for(o in Origem.entries) for(k in TaskKind.entries) for(a in listOf(false,true)) for(e in listOf(false,true)) {
  val result=router.route(Request("fixture técnica",k,a,o),e)
  check(result==null || result.provider=="Local (regras)"); n++
 }
 check(router.route(Request("Meu RH",TaskKind.TEXT,true,Origem.PUBLICA_REVISADA))?.provider=="Local");n++
 check(calls==0);n++
 println("$n verificações legacy; zero chamadas ao mock remoto")
}
