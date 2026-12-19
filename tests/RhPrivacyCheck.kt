import com.mahoraga.ai.nexus.*
import kotlin.coroutines.*
fun main(){
 var calls=0
 val fake=object:IAProvider{
 override val nome="Mock";override val remoto=true;override val custo=Custo.GRATUITO;override val tipos=setOf(Tipo.TEXTO)
 override fun disponivel()=true
 override suspend fun responder(pedido:Pedido):Resposta{calls++;return Resposta("fixture",nome,true)}
 }
 suspend fun run(){
 val router=NexusRouter(listOf(fake))
 val blocked=listOf("TOTVS", "Meu RH", "meu-rh", "RH LOCK", "espelho de ponto", "registro de ponto", "batídas de ponto", "T\u200bOTVS", "folha de ponto")
 for(s in blocked){check(router.route(Pedido(s,Tipo.TEXTO,true,true),false).texto==RhPrivacyGate.message)}
 check(calls==0)
 check(router.route(Pedido("curso de Kotlin",Tipo.TEXTO,true,true,origem=Origem.PUBLICA_REVISADA),false).provedor=="Mock")
 check(calls==1)
 println("12 verificações aprovadas; mock local, nenhuma rede")
 }
 ::run.startCoroutine(object:Continuation<Unit>{override val context=EmptyCoroutineContext;override fun resumeWith(result:Result<Unit>){result.getOrThrow()}})
}
