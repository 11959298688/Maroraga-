import com.mahoraga.ai.field.FieldOcrPolicy
fun main(){
 check(FieldOcrPolicy.normalize("  placa  ")=="placa")
 check(FieldOcrPolicy.normalize("   ").isEmpty())
 check(FieldOcrPolicy.normalize("a".repeat(21000)).length==20000)
 check(!FieldOcrPolicy.canExport("texto",true))
 check(!FieldOcrPolicy.canExport("",false))
 check(FieldOcrPolicy.canExport("texto",false))
 println("6/6 verificações de política OCR aprovadas (JVM; sem câmera ou ML Kit)")
}
