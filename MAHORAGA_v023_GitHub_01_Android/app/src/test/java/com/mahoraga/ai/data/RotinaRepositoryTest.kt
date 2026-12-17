package com.mahoraga.ai.data
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.junit.Assert.*
class RotinaRepositoryTest {
 private class Fake:RotinaDao {
  private val rows=MutableStateFlow<List<Rotina>>(emptyList())
  override fun todos()=rows
  override suspend fun buscar(id:String)=rows.value.firstOrNull{it.id==id}
  override suspend fun salvar(item:Rotina){rows.value=rows.value.filterNot{it.id==item.id}+item}
  override suspend fun excluir(id:String){rows.value=rows.value.filterNot{it.id==id}}
 }
 @Test fun salvarBuscarExcluir()=runBlocking {
  val repo=RotinaRepository(Fake()); val item=Rotina("r","Estudar",1)
  repo.salvar(item); assertEquals(item,repo.buscar(item.id)); repo.excluir(item.id); assertNull(repo.buscar(item.id))
 }
}
