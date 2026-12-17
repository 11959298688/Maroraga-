package com.mahoraga.ai.domain
data class AppSignals(val unknownSource:Boolean,val sensitivePermissions:Int,val batteryAnomaly:Boolean)
fun review(s:AppSignals):List<String> = buildList {
 if(s.unknownSource)add("Origem desconhecida: verificar procedência")
 if(s.sensitivePermissions>2)add("Revisar necessidade das permissões")
 if(s.batteryAnomaly)add("Investigar consumo; não comprova malware")
}
