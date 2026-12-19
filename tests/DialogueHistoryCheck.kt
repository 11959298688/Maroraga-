import com.mahoraga.ai.nexus.*
fun main(){
 check(DialogueHistory.append("","Kotlin",true)=="Kotlin")
 check(DialogueHistory.append("Kotlin","funções",true)=="Kotlin\n---\nfunções")
 check(DialogueHistory.append("","Kotlin",false)==null)
 check(DialogueHistory.append(""," ",true)==null)
 check(DialogueHistory.append("","Meu RH",true)==null)
 check(DialogueHistory.append("TOTVS","Kotlin",true)==null)
 check(DialogueHistory.append("","x".repeat(2000),true)?.length==2000)
 check(DialogueHistory.append("x".repeat(1999),"y",true)==null)
 println("8 checks passed")
}
