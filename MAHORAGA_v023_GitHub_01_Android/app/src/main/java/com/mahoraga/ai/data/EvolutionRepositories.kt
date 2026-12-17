package com.mahoraga.ai.data
class PreferenciaRepository(private val dao:PreferenciaDao) {
 fun todos()=dao.todos()
 suspend fun buscar(id:String)=dao.buscar(id)
 suspend fun excluir(id:String)=dao.excluir(id)
 suspend fun salvar(item:Preferencia) {
 require(item.nome.isNotBlank())
 dao.salvar(item)
 }
}
class ProcedimentoAprendidoRepository(private val dao:ProcedimentoAprendidoDao) {
 fun todos()=dao.todos()
 suspend fun buscar(id:String)=dao.buscar(id)
 suspend fun excluir(id:String)=dao.excluir(id)
 suspend fun salvar(item:ProcedimentoAprendido) {
 require(item.id.isNotBlank())
 require(item.tentativas>0 && item.pacote.isNotBlank())
 dao.salvar(item)
 }
 suspend fun reutilizavel(id:String,simulado:Boolean):ProcedimentoAprendido? = dao.buscar(id)?.takeIf { it.sucesso && it.simulado==simulado }
}
class RotinaRepository(private val dao:RotinaDao) {
 fun todos()=dao.todos()
 suspend fun buscar(id:String)=dao.buscar(id)
 suspend fun excluir(id:String)=dao.excluir(id)
 suspend fun salvar(item:Rotina) {
 require(item.id.isNotBlank())
 dao.salvar(item)
 }
}
class FonteConfiabilidadeRepository(private val dao:FonteConfiabilidadeDao) {
 fun todos()=dao.todos()
 suspend fun buscar(id:String)=dao.buscar(id)
 suspend fun excluir(id:String)=dao.excluir(id)
 suspend fun salvar(item:FonteConfiabilidade) {
 require(item.url.isNotBlank())
 require(item.url.startsWith("https://") && item.confiabilidade in 0..100)
 dao.salvar(item)
 }
}
class LogErroCorrecaoRepository(private val dao:LogErroCorrecaoDao) {
 fun todos()=dao.todos()
 suspend fun buscar(id:String)=dao.buscar(id)
 suspend fun excluir(id:String)=dao.excluir(id)
 suspend fun salvar(item:LogErroCorrecao) {
 require(item.id.isNotBlank())
 dao.salvar(item)
 }
}
