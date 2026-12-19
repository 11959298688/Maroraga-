package com.mahoraga.ai.data
import android.content.Context
import androidx.room.*
@Database(entities=[Preferencia::class,ProcedimentoAprendido::class,Rotina::class,FonteConfiabilidade::class,LogErroCorrecao::class],version=1,exportSchema=true)
abstract class EvolutionDatabase:RoomDatabase(){
 abstract fun preferencia():PreferenciaDao
 abstract fun procedimentoAprendido():ProcedimentoAprendidoDao
 abstract fun rotina():RotinaDao
 abstract fun fonteConfiabilidade():FonteConfiabilidadeDao
 abstract fun logErroCorrecao():LogErroCorrecaoDao
 companion object {
 @Volatile private var instance:EvolutionDatabase?=null
 fun open(context:Context):EvolutionDatabase=instance ?: synchronized(this){instance ?: Room.databaseBuilder(context.applicationContext,EvolutionDatabase::class.java,"mahoraga_evolution").build().also{instance=it}}
 }
}
