package com.mahoraga.ai.field
import android.content.Context
class FieldSafetyStore(context:Context){
 private val prefs=context.getSharedPreferences("field_safety",Context.MODE_PRIVATE)
 fun contact()=prefs.getString("contact","").orEmpty()
 fun save(raw:String):Boolean {val number=FieldSafetyPolicy.phone(raw)?:return false;return prefs.edit().putString("contact",number).commit()}
 fun remove(){prefs.edit().remove("contact").apply()}
 fun events()=prefs.getString("events","").orEmpty().lines().filter{it.isNotBlank()}
 fun record(event:String){require(event in setOf("SIMULACAO","CANCELADO","RASCUNHO_ABERTO","FALHA"));prefs.edit().putString("events",FieldSafetyPolicy.events(events(),"${System.currentTimeMillis()} $event").joinToString("\n")).apply()}
 fun clear(){prefs.edit().remove("events").apply()}
}
