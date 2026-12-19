import com.mahoraga.ai.ui.ReplySpeechPolicy as P
fun main(){
 check(P.allowed("Olá!",100));check(!P.allowed("",100));check(!P.allowed("abc",2));check(!P.allowed("Meu RH",100));check(P.voiceAllowed("pt","BR",false,false));check(!P.voiceAllowed("pt","BR",true,false));check(!P.voiceAllowed("pt","BR",false,true));check(!P.voiceAllowed("pt","PT",false,false));check(!P.voiceAllowed("en","US",false,false));println("9 verificações aprovadas — política JVM, sem áudio Android")
}
