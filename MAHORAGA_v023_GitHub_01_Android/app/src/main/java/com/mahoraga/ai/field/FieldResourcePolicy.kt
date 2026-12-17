package com.mahoraga.ai.field
object FieldResourcePolicy {
 fun restricted(thermal:Int?, temperatureC:Float?) = (thermal != null && thermal >= 3) || (temperatureC != null && temperatureC >= 45f)
 fun gpsAllowed(now:Long,last:Long?) = last == null || (now >= last && now-last >= 30000L)
}
