package com.mahoraga.ai.data
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.junit.Assert.*
class PreferenciaRepositoryTest {
 private class Fake:PreferenciaDao {
  private val rows=MutableStateFlow<List<Preferencia>>(emptyList())
  override fun todos()=rows
  override suspend fun buscar(id:String)=rows.value.firstOrNull{it.nome==id}
  override suspend fun salvar(item:Preferencia){rows.value=rows.value.filterNot{it.nome==item.nome}+item}
  override suspend fun excluir(id:String){rows.value=rows.value.filterNot{it.nome==id}}
 }
 @Test fun salvarBuscarExcluir()=runBlocking {
  val repo=PreferenciaRepository(Fake()); val item=Preferencia("voz","Marquês")
  repo.salvar(item); assertEquals(item,repo.buscar(item.nome)); repo.excluir(item.nome); assertNull(repo.buscar(item.nome))
 }
}
