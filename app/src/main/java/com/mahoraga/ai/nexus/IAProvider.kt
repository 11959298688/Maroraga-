package com.mahoraga.ai.nexus

enum class Tipo { TEXTO, IMAGEM, VIDEO, CODIGO, PESQUISA }
enum class Custo { GRATUITO, PAGO, DESCONHECIDO }
enum class Origem { DESCONHECIDA, PUBLICA_REVISADA, RH, MEMORIA, CAPTURA, EMAIL }
data class Pedido(val texto:String,val tipo:Tipo,val autorizaRede:Boolean=false,val autorizaCusto:Boolean=false,val anexos:List<Anexo> = emptyList(),val origem:Origem=Origem.DESCONHECIDA,val reviewPermit:ReviewPermit?=null)
data class Anexo(val mime:String,val dados:ByteArray)
data class Resposta(val texto:String,val provedor:String,val simulada:Boolean=false)
interface IAProvider {
 val nome:String
 val remoto:Boolean
 val custo:Custo
 val tipos:Set<Tipo>
 fun disponivel():Boolean
 suspend fun responder(pedido:Pedido):Resposta
}
class LocalProvider:IAProvider {
 override val nome="Local"; override val remoto=false; override val custo=Custo.GRATUITO
 override val tipos=setOf(Tipo.TEXTO,Tipo.CODIGO,Tipo.PESQUISA,Tipo.IMAGEM,Tipo.VIDEO)
 override fun disponivel()=true
 override suspend fun responder(pedido:Pedido)=Resposta("Modo offline: não há modelo local instalado. Não foi gerado conteúdo nem realizada pesquisa. Tente novamente com um provedor autorizado.",nome,true)
}
class NexusRouter(private val providers:List<IAProvider>) {
 suspend fun route(p:Pedido,economico:Boolean=true,preferido:String="Local"):Resposta {
  require(p.texto.isNotBlank() && p.texto.length<=16000)
  if(RhPrivacyGate.blocked(p.texto)) return Resposta(RhPrivacyGate.message,"Local",true)
  val offline = providers.firstOrNull { !it.remoto && p.tipo in it.tipos && it.disponivel() } ?: LocalProvider()
  if(p.anexos.isNotEmpty()) return Resposta("Anexos ainda não suportados; nenhum dado enviado.","Local",true)
  val candidatos=providers.filter { it.remoto && p.origem==Origem.PUBLICA_REVISADA && p.autorizaRede && p.tipo in it.tipos && it.disponivel() && (it.custo==Custo.GRATUITO || (!economico && p.autorizaCusto)) }
   .sortedWith(compareBy<IAProvider>{if(it.custo==Custo.GRATUITO) 0 else 1}.thenBy{if(it.nome==preferido) 0 else 1})
  // No automatic retries or paid fallback: a failed request may already have incurred cost.
  val escolhido=candidatos.firstOrNull()
  if(escolhido!=null) try { return escolhido.responder(p) } catch(e:java.util.concurrent.CancellationException){throw e} catch(e:Exception){return offline.responder(p)}
  return offline.responder(p)
 }
}
