package com.mahoraga.ai.field
import java.util.Locale
sealed interface LifeCommand { data class Route(val destination:String):LifeCommand; data class Note(val text:String):LifeCommand; data object Agenda:LifeCommand; data object Notes:LifeCommand }
object FieldLifePolicy {
 fun parse(raw:String):LifeCommand? {
  val s=raw.trim().replace(Regex("(?i)^mahoraga[, ]+"),"").trim(); val lower=s.lowercase(Locale.ROOT)
  fun value(prefix:String)=s.substring(prefix.length).trim().takeIf{it.isNotEmpty() && it.length<=500 && it.none{c->c.isISOControl()}}
  return when {lower.startsWith("me leve para ")->value("me leve para ")?.let{LifeCommand.Route(it)};lower.startsWith("salvar lembrete:")->value("salvar lembrete:")?.let{LifeCommand.Note(it)};lower in listOf("próximo compromisso","quais são meus compromissos","quais são meus compromissos?")->LifeCommand.Agenda;lower=="meus lembretes"->LifeCommand.Notes;else->null}
 }
 fun near(now:Long,start:Long)=start>=now && start-now<=30*60*1000L
}
