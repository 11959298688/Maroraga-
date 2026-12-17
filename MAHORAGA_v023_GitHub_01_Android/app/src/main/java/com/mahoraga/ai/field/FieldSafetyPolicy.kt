package com.mahoraga.ai.field
import java.util.Locale
object FieldSafetyPolicy {
 const val MAX_AGE_MS=120000L
 fun phone(raw:String):String? = raw.trim().replace(Regex("[ ()-]"), "").takeIf{it.matches(Regex("\\+?[0-9]{8,15}"))}
 fun message(phone:String,lat:Double,lon:Double,ageMs:Long,authorized:Boolean,confirmed:Boolean):String? {
  if(!authorized || !confirmed || FieldSafetyPolicy.phone(phone)==null || ageMs !in 0..MAX_AGE_MS || !lat.isFinite() || !lon.isFinite() || lat !in -90.0..90.0 || lon !in -180.0..180.0)return null
  return String.format(Locale.US,"Preciso de ajuda. Minha localização estimada: %.5f, %.5f. Por favor, entre em contato comigo.",lat,lon)
 }
 fun events(previous:List<String>,event:String)= (previous+event).takeLast(50)
}
