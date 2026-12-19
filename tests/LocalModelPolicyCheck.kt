import com.mahoraga.ai.nexus.LocalModelPolicy as P
fun main(){
 val s=P.State.VERIFIED
 check(P.assess(false,true,4096,2048,true)==P.State.NOT_INSTALLED)
 check(P.assess(true,false,4096,2048,true)==P.State.UNVERIFIED)
 check(P.assess(true,true,1024,2048,true)==P.State.INSUFFICIENT_MEMORY)
 check(P.assess(true,true,4096,2048,false)==P.State.READY_TO_TEST)
 check(P.assess(true,true,4096,2048,true)==s)
 check(P.assess(true,true,4096,0,true)==P.State.UNVERIFIED)
 check(P.mayUse(s,"Olá","",true))
 check(!P.mayUse(s,"Olá","",false))
 check(!P.mayUse(s,"Olá","Meu RH",true))
 check(!P.mayUse(P.State.READY_TO_TEST,"Olá","",true))
 check(!P.mayUse(s,"a".repeat(4001),"",true))
 println("11/11 assertions passed (synthetic inputs; no inference)")
}
