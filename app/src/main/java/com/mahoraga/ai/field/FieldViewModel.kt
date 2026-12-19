package com.mahoraga.ai.field
import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
class FieldViewModel(app:Application):AndroidViewModel(app){
 private val service=FieldService(app)
 data class State(val battery:FieldService.Battery=FieldService.Battery(null,false),val location:Location?=null,val status:String="Localização não solicitada",val busy:Boolean=false,val discreet:Boolean=true)
 private val mutable=MutableStateFlow(State());val state=mutable.asStateFlow()
 fun refresh(){mutable.value=mutable.value.copy(battery=service.battery())}
 private var lastGps:Long?=null
 fun stopLocation(){service.cancel();mutable.value=mutable.value.copy(location=null,busy=false,status="Consulta interrompida")}
 fun locate(){val now=android.os.SystemClock.elapsedRealtime();if(readFieldResources(getApplication()).restricted || !FieldResourcePolicy.gpsAllowed(now,lastGps)){mutable.value=mutable.value.copy(status="Aguarde 30 segundos ou deixe o aparelho esfriar.");return};lastGps=now;mutable.value=mutable.value.copy(location=null,busy=true,status="Consultando localização…");service.locate{location,status->mutable.value=mutable.value.copy(location=location,status=status,busy=false)}}
 fun discreet(value:Boolean){mutable.value=mutable.value.copy(discreet=value)}
 fun stop(){service.cancel();mutable.value=State()}
 override fun onCleared(){service.cancel();super.onCleared()}
}
