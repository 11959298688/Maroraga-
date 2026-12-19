import com.mahoraga.ai.nexus.ChatDispatch
import com.mahoraga.ai.nexus.ChatDispatch.Mode
fun main(){
 check(ChatDispatch.decide("Olá","",false,false)==Mode.LOCAL)
 check(ChatDispatch.decide("Olá","",true,true)==Mode.ONLINE)
 check(ChatDispatch.decide("Olá","",true,false)==Mode.NEED_CONSENT)
 check(ChatDispatch.decide("Olá","",false,true)==Mode.NEED_CONSENT)
 check(ChatDispatch.decide("Meu RH","",true,true)==Mode.BLOCKED)
 check(ChatDispatch.decide("Olá","TOTVS",false,false)==Mode.BLOCKED)
 check(ChatDispatch.decide(" ","",true,true)==Mode.INVALID)
 check(ChatDispatch.decide("x".repeat(4001),"",true,true)==Mode.INVALID)
 check(ChatDispatch.decide("Olá","x".repeat(2001),true,true)==Mode.INVALID)
 check(ChatDispatch.decide("Olá","x".repeat(2000),true,true)==Mode.ONLINE)
 println("10 checks passed")
}
