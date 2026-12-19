package com.mahoraga.ai.domain

enum class Origem { LOJA_CONHECIDA, OUTRA, DESCONHECIDA }
data class SinaisApp(val pacote:String,val origem:Origem,val permissoesConcedidas:Set<String>,val consumoPercentual:Double?=null)
data class Alerta(val codigo:String,val mensagem:String)
object GuardianAssessment {
 private val sensiveis=setOf("android.permission.RECORD_AUDIO","android.permission.CAMERA","android.permission.ACCESS_FINE_LOCATION","android.permission.READ_CONTACTS","android.permission.READ_SMS")
 fun avaliar(s:SinaisApp):List<Alerta> = buildList {
  if(s.origem!=Origem.LOJA_CONHECIDA) add(Alerta("ORIGEM","Origem não reconhecida; confira a procedência. Não comprova malware."))
  val encontrados=s.permissoesConcedidas.intersect(sensiveis)
  if(encontrados.isNotEmpty()) add(Alerta("PERMISSOES","Revise permissões concedidas: ${encontrados.sorted().joinToString()}"))
  if(s.consumoPercentual?.let{it.isFinite() && it in 20.0..100.0}==true) add(Alerta("BATERIA","Consumo informado elevado; investigar contexto. Limiar experimental."))
 }
 fun quedaPorHora(inicio:Int,fim:Int,minutos:Long,carregando:Boolean):Double? {
  if(carregando || inicio !in 0..100 || fim !in 0..100 || fim>inicio || minutos<15) return null
  return (inicio-fim)*60.0/minutos
 }
}
