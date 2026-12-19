package com.mahoraga.ai.nexus

/** One-use, in-memory approval bound to the exact request and destination. */
class ReviewPermit private constructor(private val text:String, private val type:Tipo, private val destination:String, private val cost:Boolean, private val model:String, private val clock:()->Long, private val issued:Long) {
 private var used=false
 @Synchronized fun consume(p:Pedido, provider:String, model:String):Boolean {
  val age=clock()-issued
  if(used || age<0 || age>=60_000 || model!=this.model || provider!=destination || p.texto!=text || p.tipo!=type || p.autorizaCusto!=cost || !p.autorizaRede || p.origem!=Origem.PUBLICA_REVISADA || p.anexos.isNotEmpty() || RhPrivacyGate.blocked(p.texto)) return false
  used=true
  return true
 }
 companion object {
  fun issue(p:Pedido, destination:String, model:String, clock:()->Long = { System.nanoTime()/1_000_000 }):ReviewPermit? = if(p.autorizaRede && p.origem==Origem.PUBLICA_REVISADA && p.anexos.isEmpty() && !RhPrivacyGate.blocked(p.texto) && p.texto.isNotBlank() && p.texto.length<=16000 && destination.isNotBlank() && model.isNotBlank()) ReviewPermit(p.texto,p.tipo,destination,p.autorizaCusto,model,clock,clock()) else null
 }
}
