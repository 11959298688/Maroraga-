package com.mahoraga.ai.data
import androidx.room.*
@Entity data class Preferencia(@PrimaryKey val nome:String,val valor:String)
@Entity data class ProcedimentoAprendido(@PrimaryKey val id:String,val nome:String,val pacote:String,val passos:String,val seletores:String,val atualizadoEm:Long,val sucesso:Boolean,val simulado:Boolean,val tentativas:Int=1)
@Entity data class Rotina(@PrimaryKey val id:String,val titulo:String,val horario:Long,val concluida:Boolean=false)
@Entity data class FonteConfiabilidade(@PrimaryKey val url:String,val titulo:String,val verificadaEm:Long,val confiabilidade:Int)
@Entity data class LogErroCorrecao(@PrimaryKey val id:String,val procedimentoId:String,val erro:String,val correcao:String,val data:Long,val simulado:Boolean)
