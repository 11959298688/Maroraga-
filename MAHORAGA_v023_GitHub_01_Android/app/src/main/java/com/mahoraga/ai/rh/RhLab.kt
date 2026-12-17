package com.mahoraga.ai.rh
import java.time.LocalDateTime
import java.time.Duration

data class Batida(val instante: LocalDateTime, val tipo: String, val motivo: String, val justificativa: String)
enum class Estado { REVISAO, DUPLICADA, CONFIRMACAO, BIOMETRIA, INTERFACE_ALTERADA, VERIFICAR_ESPELHO, SIMULADO_VERIFICADO }
class RhLab {
 fun avaliar(inicio: LocalDateTime, fim: LocalDateTime, b: Batida, existentes: List<Batida>, seletoresValidos: Boolean, confirmado: Boolean, biometriaSimulada: Boolean, espelho: List<Batida>): Estado {
  if (!seletoresValidos) return Estado.INTERFACE_ALTERADA
  if (fim.isBefore(inicio) || Duration.between(inicio,fim).toHours()>24 || b.instante.isBefore(inicio) || b.instante.isAfter(fim) || b.tipo !in setOf("Entrada","Saída") || b.motivo.isBlank() || b.justificativa.isBlank()) return Estado.REVISAO
  fun igual(x:Batida)=x.instante.withSecond(0).withNano(0)==b.instante.withSecond(0).withNano(0)
  if(existentes.any(::igual)) return Estado.DUPLICADA
  if(!confirmado) return Estado.CONFIRMACAO
  if(!biometriaSimulada) return Estado.BIOMETRIA
  return if(espelho.any { igual(it) && it.tipo==b.tipo }) Estado.SIMULADO_VERIFICADO else Estado.VERIFICAR_ESPELHO
 }
}
