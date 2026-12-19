package com.mahoraga.ai.rh
import java.time.LocalDateTime
import java.time.Duration

/** Read-only review. No transport, persistence, or record creation. */
object RhLock {
 enum class Decision { BLOCKED_REAL, NEED_CONFIRMATION, REVIEW, DUPLICATE, SIMULATED_REVIEW }
 data class Review(val decision:Decision,val actualDate:java.time.LocalDate?=null,val shiftDate:java.time.LocalDate?=null)
 fun review(real:Boolean,confirmed:Boolean,authenticated:Boolean,start:LocalDateTime,end:LocalDateTime,input:Batida?,existing:List<Batida>):Review {
  if(real) return Review(Decision.BLOCKED_REAL)
  if(!confirmed && !authenticated) return Review(Decision.NEED_CONFIRMATION)
  if(input==null || end.isBefore(start) || Duration.between(start,end)>Duration.ofHours(24) || input.instante.isBefore(start) || input.instante.isAfter(end) || input.tipo !in setOf("Entrada","Saída") || input.motivo.isBlank() || input.justificativa.isBlank()) return Review(Decision.REVIEW)
  if(existing.any{it.instante.withSecond(0).withNano(0)==input.instante.withSecond(0).withNano(0)}) return Review(Decision.DUPLICATE)
  return Review(Decision.SIMULATED_REVIEW,input.instante.toLocalDate(),start.toLocalDate())
 }
}
