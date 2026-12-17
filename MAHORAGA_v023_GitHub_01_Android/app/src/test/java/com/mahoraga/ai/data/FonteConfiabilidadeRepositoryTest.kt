package com.mahoraga.ai.data
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.junit.Assert.*
class FonteConfiabilidadeRepositoryTest {
 private class Fake:FonteConfiabilidadeDao {
  private val rows=MutableStateFlow<List<FonteConfiabilidade>>(emptyList())
  override fun todos()=rows
  override suspend fun buscar(id:String)=rows.value.firstOrNull{it.url==id}
  override suspend fun salvar(item:FonteConfiabilidade){rows.value=rows.value.filterNot{it.url==item.url}+item}
  override suspend fun excluir(id:String){rows.value=rows.value.filterNot{it.url==id}}
 }
 @Test fun salvarBuscarExcluir()=runBlocking {
  val repo=FonteConfiabilidadeRepository(Fake()); val item=FonteConfiabilidade("https://example.org","Teste",1,50)
  repo.salvar(item); assertEquals(item,repo.buscar(item.url)); repo.excluir(item.url); assertNull(repo.buscar(item.url))
 }
}
