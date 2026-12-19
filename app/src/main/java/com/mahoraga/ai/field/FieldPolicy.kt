package com.mahoraga.ai.field
object FieldPolicy {
 fun lowBattery(percent:Int?, charging:Boolean)=percent != null && percent in 0..20 && !charging
 fun validCoordinates(lat:Double,lon:Double)=lat.isFinite() && lon.isFinite() && lat in -90.0..90.0 && lon in -180.0..180.0
}
