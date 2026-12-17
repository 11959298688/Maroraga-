package com.mahoraga.ai.data
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.junit.Assert.*
class LogErroCorrecaoRepositoryTest {
 private class Fake:LogErroCorrecaoDao {
  private val rows=MutableStateFlow<List<LogErroCorrecao>>(emptyList())
  override fun todos()=rows
  override suspend fun buscar(id:String)=rows.value.firstOrNull{it.id==id}
  override suspend fun salvar(item:LogErroCorrecao){rows.value=rows.value.filterNot{it.id==item.id}+item}
  override suspend fun excluir(id:String){rows.value=rows.value.filterNot{it.id==id}}
 }
 @Test fun salvarBuscarExcluir()=runBlocking {
  val repo=LogErroCorrecaoRepository(Fake()); val item=LogErroCorrecao("l","p","ausente","revisar",1,true)
  repo.salvar(item); assertEquals(item,repo.buscar(item.id)); repo.excluir(item.id); assertNull(repo.buscar(item.id))
 }
}
