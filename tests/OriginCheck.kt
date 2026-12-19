import com.mahoraga.ai.nexus.*
import kotlin.coroutines.*
fun main(){
 var calls=0
 val mock=object:IAProvider{override val nome="Mock";override val remoto=true;override val custo=Custo.GRATUITO;override val tipos=setOf(Tipo.TEXTO);override fun disponivel()=true;override suspend fun responder(pedido:Pedido):Resposta{calls++;return Resposta("fixture",nome,true)}}
 suspend fun run(){val router=NexusRouter(listOf(mock));var n=0
 for(o in Origem.entries.filter{it!=Origem.PUBLICA_REVISADA}){check(router.route(Pedido("fixture neutra",Tipo.TEXTO,true,true,origem=o)).provedor=="Local");n++}
 check(calls==0);n++
 check(router.route(Pedido("fixture pública",Tipo.TEXTO,false,true,origem=Origem.PUBLICA_REVISADA)).provedor=="Local");n++
 check(router.route(Pedido("Meu RH",Tipo.TEXTO,true,true,origem=Origem.PUBLICA_REVISADA)).provedor=="Local");n++
 check(router.route(Pedido("fixture pública",Tipo.TEXTO,true,true,origem=Origem.PUBLICA_REVISADA)).provedor=="Mock");n++
 check(calls==1);n++;println("$n verificações de origem aprovadas; mock sem rede")}
 ::run.startCoroutine(object:Continuation<Unit>{override val context=EmptyCoroutineContext;override fun resumeWith(result:Result<Unit>){result.getOrThrow()}})
}
