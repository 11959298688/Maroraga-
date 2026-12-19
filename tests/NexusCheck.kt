import com.mahoraga.ai.nexus.*
import kotlin.coroutines.*
fun main(){
 var calls=0
 val fake=object:IAProvider{override val nome="Fake";override val remoto=true;override val custo=Custo.DESCONHECIDO;override val tipos=setOf(Tipo.TEXTO);override fun disponivel()=true;override suspend fun responder(pedido:Pedido):Resposta{calls++;return Resposta("fixture",nome,true)}}
 suspend fun tests(){val r=NexusRouter(listOf(fake));check(r.route(Pedido("oi",Tipo.TEXTO)).provedor=="Local");check(r.route(Pedido("oi",Tipo.TEXTO,true,true)).provedor=="Local");check(r.route(Pedido("oi",Tipo.TEXTO,true,false),false).provedor=="Local");check(r.route(Pedido("oi",Tipo.VIDEO,true,true),false).provedor=="Local");check(calls==0);check(r.route(Pedido("oi",Tipo.TEXTO,true,true),false).provedor=="Fake");check(calls==1);println("7 verificações aprovadas; provedor fictício, nenhuma rede")}
 ::tests.startCoroutine(object:Continuation<Unit>{override val context=EmptyCoroutineContext;override fun resumeWith(result:Result<Unit>){result.getOrThrow()}})
}
