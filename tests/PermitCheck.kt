import com.mahoraga.ai.nexus.*
fun main(){
 val p=Pedido("fixture pública",Tipo.TEXTO,true,true,origem=Origem.PUBLICA_REVISADA)
 var n=0
 fun verify(b:Boolean){check(b);n++}
 fun permit()=ReviewPermit.issue(p,"Mock","model-a")!!
 verify(!permit().consume(p,"Outro","model-a"))
 verify(!permit().consume(p.copy(texto="alterado"),"Mock","model-a"))
 verify(!permit().consume(p.copy(tipo=Tipo.CODIGO),"Mock","model-a"))
 verify(!permit().consume(p.copy(autorizaCusto=false),"Mock","model-a"))
 verify(!permit().consume(p.copy(autorizaRede=false),"Mock","model-a"))
 verify(!permit().consume(p.copy(origem=Origem.RH),"Mock","model-a"))
 verify(!permit().consume(p.copy(anexos=listOf(Anexo("text/plain",byteArrayOf(1)))),"Mock","model-a"))
 verify(ReviewPermit.issue(p.copy(texto="Meu RH"),"Mock","model-a")==null)
 verify(ReviewPermit.issue(p.copy(origem=Origem.DESCONHECIDA),"Mock","model-a")==null)
 val a=permit();verify(a.consume(p,"Mock","model-a"));verify(!a.consume(p,"Mock","model-a"))
 var now=100L
 val timed=ReviewPermit.issue(p,"Mock","model-a"){now}!!
 verify(!timed.consume(p,"Mock","model-b"))
 now+=60000;verify(!timed.consume(p,"Mock","model-a"))
 val rollback=ReviewPermit.issue(p,"Mock","model-a"){now}!!
 now--;verify(!rollback.consume(p,"Mock","model-a"))
 val concurrent=permit();val wins=java.util.concurrent.atomic.AtomicInteger()
 val threads=(1..32).map{Thread{if(concurrent.consume(p,"Mock","model-a")) wins.incrementAndGet()}}
 threads.forEach{it.start()};threads.forEach{it.join()};verify(wins.get()==1)
 verify(ReviewPermit.issue(p,"Mock","")==null)
 println("$n verificações de autorização aprovadas (sem rede)")
}
