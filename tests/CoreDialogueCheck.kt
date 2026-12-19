import com.mahoraga.ai.nexus.*
fun main(){
 check(CoreDialogue.prepare("Explique Kotlin",true,true)?.texto?.contains("Explique Kotlin")==true)
 check(CoreDialogue.prepare("Explique Kotlin",false,true)==null)
 check(CoreDialogue.prepare("Explique Kotlin",true,false)==null)
 check(CoreDialogue.prepare("Meu RH",true,true)==null)
 check(CoreDialogue.prepare(" ",true,true)==null)
 check(CoreDialogue.prepare("a".repeat(4001),true,true)==null)
 check(CoreDialogue.prepare("Continue",true,true,"Kotlin: funções")?.texto?.contains("Kotlin: funções")==true)
 check(CoreDialogue.prepare("Continue",true,true,"Meu RH")==null)
 check(CoreDialogue.prepare("Continue",true,true,"x".repeat(2001))==null)
 check(CoreDialogue.prepare("Continue",false,true,"Kotlin")==null)
 check(CoreDialogue.prepare("Continue",true,true)?.texto?.contains("Contexto público")==false)
 println("11 checks passed")
}
