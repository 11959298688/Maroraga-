package com.mahoraga.ai.data
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Test
import org.junit.Assert.*
class ProcedimentoAprendidoRepositoryTest {
 private class Fake:ProcedimentoAprendidoDao {
  private val rows=MutableStateFlow<List<ProcedimentoAprendido>>(emptyList())
  override fun todos()=rows
  override suspend fun buscar(id:String)=rows.value.firstOrNull{it.id==id}
  override suspend fun salvar(item:ProcedimentoAprendido){rows.value=rows.value.filterNot{it.id==item.id}+item}
  override suspend fun excluir(id:String){rows.value=rows.value.filterNot{it.id==id}}
 }
 @Test fun salvarBuscarExcluir()=runBlocking {
  val repo=ProcedimentoAprendidoRepository(Fake()); val item=ProcedimentoAprendido("p","Abrir","lab.demo","passo","seletor",1,true,true)
  repo.salvar(item); assertEquals(item,repo.buscar(item.id)); repo.excluir(item.id); assertNull(repo.buscar(item.id))
 }
 @Test fun simulacaoNaoViraReal()=runBlocking { val repo=ProcedimentoAprendidoRepository(Fake()); repo.salvar(ProcedimentoAprendido("p","Abrir","lab.demo","passo","seletor",1,true,true)); assertNull(repo.reutilizavel("p",false)); assertNotNull(repo.reutilizavel("p",true)) }
}
