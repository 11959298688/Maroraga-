package com.mahoraga.rhreview
import java.time.LocalDateTime
import java.time.Duration
object ReviewPolicy {
 data class Result(val status:String,val actual:String="",val shift:String="")
 fun review(start:String,end:String,actual:String,existing:String,mirror:String,confirmed:Boolean,real:Boolean=false):Result {
  if(real) return Result("BLOQUEADO: ambiente real")
  if(!confirmed) return Result("Confirmação individual necessária")
  val s=runCatching{LocalDateTime.parse(start)}.getOrNull() ?: return Result("Data inicial inválida")
  val e=runCatching{LocalDateTime.parse(end)}.getOrNull() ?: return Result("Data final inválida")
  val a=runCatching{LocalDateTime.parse(actual)}.getOrNull() ?: return Result("Data real inválida")
  if(e<=s || Duration.between(s,e)>Duration.ofHours(24) || a<s || a>e) return Result("Janela inválida — revisão manual")
  fun parse(v:String)=v.lines().filter{it.isNotBlank()}.map{LocalDateTime.parse(it.trim()).withSecond(0).withNano(0)}
  val x=runCatching{parse(existing)}.getOrNull() ?: return Result("Lista existente inválida")
  val m=runCatching{parse(mirror)}.getOrNull() ?: return Result("Espelho inválido")
  val minute=a.withSecond(0).withNano(0)
  val status=when { x.contains(minute)->"Duplicidade: não repetir"; m.count{it==minute}>1->"Espelho duplicado: revisar"; m.contains(minute)->"Horário localizado no espelho informado (tipo não verificado)"; else->"Não localizado no espelho: revisar, sem reenvio" }
  return Result(status,a.toLocalDate().toString(),s.toLocalDate().toString())
 }
}
