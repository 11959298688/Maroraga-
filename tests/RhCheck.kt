import com.mahoraga.ai.rh.*
import java.time.LocalDateTime
fun main(){
 val inicio=LocalDateTime.parse("2026-12-31T22:00"); val fim=inicio.plusHours(8)
 val b=Batida(inicio.plusHours(3),"Saída","Motivo fictício","Exercício")
 val lab=RhLab()
 fun run(x:Batida=b,old:List<Batida> = emptyList(),ui:Boolean=true,ok:Boolean=true,bio:Boolean=true,mirror:List<Batida> = listOf(b))=lab.avaliar(inicio,fim,x,old,ui,ok,bio,mirror)
 val cases=listOf(
 "virada de ano" to (b.instante.year==2027 && run()==Estado.SIMULADO_VERIFICADO),
 "data fora" to (run(x=b.copy(instante=fim.plusMinutes(1)))==Estado.REVISAO),
 "duplicata segundos" to (run(old=listOf(b.copy(instante=b.instante.plusSeconds(5))))==Estado.DUPLICADA),
 "duplicata tipo divergente" to (run(old=listOf(b.copy(tipo="Entrada")))==Estado.DUPLICADA),
 "interface mudou" to (run(ui=false)==Estado.INTERFACE_ALTERADA),
 "sem confirmação" to (run(ok=false)==Estado.CONFIRMACAO),
 "sem biometria" to (run(bio=false)==Estado.BIOMETRIA),
 "espelho ausente" to (run(mirror=emptyList())==Estado.VERIFICAR_ESPELHO),
 "espelho divergente" to (run(mirror=listOf(b.copy(tipo="Entrada")))==Estado.VERIFICAR_ESPELHO),
 "justificativa vazia" to (run(x=b.copy(justificativa=""))==Estado.REVISAO))
 cases.forEach{check(it.second){it.first};println("PASS ${it.first}")};println("${cases.size}/${cases.size}")
}
