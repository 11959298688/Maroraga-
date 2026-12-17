package com.mahoraga.ai.field
import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Entity(tableName="field_notes") data class FieldNote(@PrimaryKey(autoGenerate=true) val id:Long=0,val text:String,val created:Long)
@Dao interface FieldNoteDao {
 @Query("SELECT * FROM field_notes ORDER BY created DESC") fun notes():Flow<List<FieldNote>>
 @Insert suspend fun insert(note:FieldNote)
 @Delete suspend fun delete(note:FieldNote)
}
@Database(entities=[FieldNote::class],version=1,exportSchema=true) abstract class FieldLifeDatabase:RoomDatabase(){abstract fun notes():FieldNoteDao
 companion object { @Volatile private var instance:FieldLifeDatabase?=null
 fun get(c:Context)=instance?:synchronized(this){instance?:Room.databaseBuilder(c.applicationContext,FieldLifeDatabase::class.java,"field_life.db").build().also{instance=it}} }
}
