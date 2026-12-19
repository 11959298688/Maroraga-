package com.mahoraga.ai.data
import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
@Entity data class Procedure(@PrimaryKey(autoGenerate=true) val id:Long=0,val label:String,val createdAt:Long=System.currentTimeMillis(), @ColumnInfo(defaultValue="''") val appPackage:String="", @ColumnInfo(defaultValue="''") val steps:String="", @ColumnInfo(defaultValue="''") val selectors:String="", @ColumnInfo(defaultValue="0") val success:Boolean=false)
@Entity data class UserPreference(@PrimaryKey val name:String,val value:String)
@Entity data class Routine(@PrimaryKey(autoGenerate=true) val id:Long=0,val label:String,val dueAt:Long,val completed:Boolean=false)
@Entity data class TrustedSource(@PrimaryKey val url:String,val title:String,val verifiedAt:Long)
@Entity data class Correction(@PrimaryKey(autoGenerate=true) val id:Long=0,val error:String,val correction:String,val createdAt:Long)
@Dao interface ProcedureDao {
 @Query("SELECT * FROM Procedure ORDER BY id DESC LIMIT 100") fun recent():Flow<List<Procedure>>
 @Insert suspend fun add(value:Procedure)
 @Query("DELETE FROM Procedure") suspend fun clear()
}
@Dao interface MemoryDao {
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun preference(v:UserPreference)
 @Insert suspend fun routine(v:Routine)
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun source(v:TrustedSource)
 @Insert suspend fun correction(v:Correction)
 @Query("SELECT * FROM Routine ORDER BY dueAt") fun routines():Flow<List<Routine>>
 @Query("SELECT * FROM UserPreference") fun preferences():Flow<List<UserPreference>>
 @Query("SELECT * FROM TrustedSource") fun sources():Flow<List<TrustedSource>>
 @Query("SELECT * FROM Correction ORDER BY createdAt DESC LIMIT 100") fun corrections():Flow<List<Correction>>
}
@Database(entities=[Procedure::class,UserPreference::class,Routine::class,TrustedSource::class,Correction::class],version=2,exportSchema=false)
abstract class MemoryDb:RoomDatabase(){
 abstract fun procedures():ProcedureDao
 abstract fun memory():MemoryDao
 companion object {
  val migration=object:Migration(1,2){override fun migrate(db:SupportSQLiteDatabase){
   db.execSQL("ALTER TABLE Procedure ADD COLUMN appPackage TEXT NOT NULL DEFAULT ''")
   db.execSQL("ALTER TABLE Procedure ADD COLUMN steps TEXT NOT NULL DEFAULT ''")
   db.execSQL("ALTER TABLE Procedure ADD COLUMN selectors TEXT NOT NULL DEFAULT ''")
   db.execSQL("ALTER TABLE Procedure ADD COLUMN success INTEGER NOT NULL DEFAULT 0")
   db.execSQL("CREATE TABLE IF NOT EXISTS UserPreference (name TEXT NOT NULL PRIMARY KEY,value TEXT NOT NULL)")
   db.execSQL("CREATE TABLE IF NOT EXISTS Routine (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,label TEXT NOT NULL,dueAt INTEGER NOT NULL,completed INTEGER NOT NULL)")
   db.execSQL("CREATE TABLE IF NOT EXISTS TrustedSource (url TEXT NOT NULL PRIMARY KEY,title TEXT NOT NULL,verifiedAt INTEGER NOT NULL)")
   db.execSQL("CREATE TABLE IF NOT EXISTS Correction (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,error TEXT NOT NULL,correction TEXT NOT NULL,createdAt INTEGER NOT NULL)")
  }}
  fun open(context:Context)=Room.databaseBuilder(context.applicationContext,MemoryDb::class.java,"mahoraga_memory").addMigrations(migration).build()
 }
}
