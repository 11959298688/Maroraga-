package com.mahoraga.ai.field
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.Debug
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

data class FieldResources(val thermal:Int?,val temperature:Float?,val pssKb:Int){
 val restricted get()=FieldResourcePolicy.restricted(thermal,temperature)
}
fun readFieldResources(c:Context):FieldResources {
 val power=c.getSystemService(PowerManager::class.java)
 val raw=c.registerReceiver(null,IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,Int.MIN_VALUE)
 return FieldResources(if(Build.VERSION.SDK_INT>=29)power.currentThermalStatus else null,raw?.takeIf{it!=Int.MIN_VALUE}?.div(10f),Debug.getPss().toInt())
}
@Composable fun FieldResourcePanel(r:FieldResources){
 Text("Memória PSS aproximada: ${r.pssKb/1024} MiB")
 Text("Temperatura da bateria: ${r.temperature?.let{"$it °C"}?:"indisponível"}")
 Text("Estado térmico Android: ${r.thermal?:"indisponível"}")
 if(r.restricted)Text("Calor elevado: câmera e sensores pausados. Pare em local fresco, longe do sol.",color=MaterialTheme.colorScheme.error)
}
