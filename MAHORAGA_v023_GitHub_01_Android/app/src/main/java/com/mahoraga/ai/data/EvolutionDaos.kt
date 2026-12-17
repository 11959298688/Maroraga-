package com.mahoraga.ai.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface PreferenciaDao {
 @Query("SELECT * FROM Preferencia") fun todos():Flow<List<Preferencia>>
 @Query("SELECT * FROM Preferencia WHERE nome = :id") suspend fun buscar(id:String):Preferencia?
 @Upsert suspend fun salvar(item:Preferencia)
 @Query("DELETE FROM Preferencia WHERE nome = :id") suspend fun excluir(id:String)
}
@Dao interface ProcedimentoAprendidoDao {
 @Query("SELECT * FROM ProcedimentoAprendido") fun todos():Flow<List<ProcedimentoAprendido>>
 @Query("SELECT * FROM ProcedimentoAprendido WHERE id = :id") suspend fun buscar(id:String):ProcedimentoAprendido?
 @Upsert suspend fun salvar(item:ProcedimentoAprendido)
 @Query("DELETE FROM ProcedimentoAprendido WHERE id = :id") suspend fun excluir(id:String)
}
@Dao interface RotinaDao {
 @Query("SELECT * FROM Rotina") fun todos():Flow<List<Rotina>>
 @Query("SELECT * FROM Rotina WHERE id = :id") suspend fun buscar(id:String):Rotina?
 @Upsert suspend fun salvar(item:Rotina)
 @Query("DELETE FROM Rotina WHERE id = :id") suspend fun excluir(id:String)
}
@Dao interface FonteConfiabilidadeDao {
 @Query("SELECT * FROM FonteConfiabilidade") fun todos():Flow<List<FonteConfiabilidade>>
 @Query("SELECT * FROM FonteConfiabilidade WHERE url = :id") suspend fun buscar(id:String):FonteConfiabilidade?
 @Upsert suspend fun salvar(item:FonteConfiabilidade)
 @Query("DELETE FROM FonteConfiabilidade WHERE url = :id") suspend fun excluir(id:String)
}
@Dao interface LogErroCorrecaoDao {
 @Query("SELECT * FROM LogErroCorrecao") fun todos():Flow<List<LogErroCorrecao>>
 @Query("SELECT * FROM LogErroCorrecao WHERE id = :id") suspend fun buscar(id:String):LogErroCorrecao?
 @Upsert suspend fun salvar(item:LogErroCorrecao)
 @Query("DELETE FROM LogErroCorrecao WHERE id = :id") suspend fun excluir(id:String)
}
