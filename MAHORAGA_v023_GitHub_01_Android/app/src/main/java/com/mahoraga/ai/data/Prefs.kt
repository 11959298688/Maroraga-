package com.mahoraga.ai.data
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
private val Context.store by preferencesDataStore("mahoraga_prefs")
class Prefs(context: Context) {
 private val store = context.applicationContext.store
 private val voice = stringPreferencesKey("voice")
 private val tone = stringPreferencesKey("tone")
 private val restStart = intPreferencesKey("rest_start")
 private val restEnd = intPreferencesKey("rest_end")
 private val preferredAi = stringPreferencesKey("preferred_ai")
 val tom = store.data.map { it[tone] ?: "Calmo" }
 val descanso = store.data.map { Pair(it[restStart] ?: 480,it[restEnd] ?: 960) }
 val iaPreferida = store.data.map { it[preferredAi] ?: "Local" }
 suspend fun setTom(value:String) { require(value.isNotBlank()); store.edit { it[tone]=value.take(40) } }
 suspend fun setDescanso(inicio:Int,fim:Int) { require(inicio in 0..1439 && fim in 0..1439); store.edit { it[restStart]=inicio; it[restEnd]=fim } }
 suspend fun setIaPreferida(value:String) { require(value in setOf("Local","ChatGPT","Claude","Gemini","DeepSeek","Grok")); store.edit { it[preferredAi]=value } }
 private val procedure = stringPreferencesKey("last_procedure")
 val voiceProfile = store.data.map { it[voice] ?: "Marquês" }
 val lastProcedure = store.data.map { it[procedure] ?: "Nenhum" }
 suspend fun setVoice(value: String) { store.edit { it[voice] = value.take(40) } }
 suspend fun rememberVerifiedDemo(value: String) { store.edit { it[procedure] = value.take(100) } }
 suspend fun clear() { store.edit { it.clear() } }
}
