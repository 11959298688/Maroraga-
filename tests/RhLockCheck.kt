import com.mahoraga.ai.rh.*
import java.time.LocalDateTime
fun main(){
 val s=LocalDateTime.parse("2000-12-31T22:00");val e=s.plusHours(8)
 val fixture=Batida(s.plusHours(3),"Saída","fixture","fixture técnica")
 fun run(real:Boolean=false,c:Boolean=true,a:Boolean=false,b:Batida?=fixture,old:List<Batida> = emptyList(),end:LocalDateTime=e)=RhLock.review(real,c,a,s,end,b,old)
 check(run(real=true,c=true,a=true).decision==RhLock.Decision.BLOCKED_REAL)
 check(run(c=false,a=false).decision==RhLock.Decision.NEED_CONFIRMATION)
 check(run(c=false,a=true).decision==RhLock.Decision.SIMULATED_REVIEW)
 check(run().decision==RhLock.Decision.SIMULATED_REVIEW)
 check(run().actualDate==e.toLocalDate() && run().shiftDate==s.toLocalDate())
 check(run(b=null).decision==RhLock.Decision.REVIEW)
 check(run(old=listOf(fixture.copy(tipo="Entrada"))).decision==RhLock.Decision.DUPLICATE)
 check(run(end=s.plusHours(24).plusSeconds(1)).decision==RhLock.Decision.REVIEW)
 check(run(b=fixture.copy(justificativa="")).decision==RhLock.Decision.REVIEW)
 println("9/9 RH LOCK: fixtures isoladas, sem rede ou escrita")
}
