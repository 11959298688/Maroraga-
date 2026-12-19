package com.mahoraga.ai.field
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mahoraga.ai.ui.Wheel
import com.mahoraga.ai.ui.WheelState
import kotlinx.coroutines.delay
import java.util.Locale
@Composable fun FieldScreen(onExit:()->Unit,vm:FieldViewModel=viewModel()){
 val context=LocalContext.current;val owner=LocalLifecycleOwner.current
 val s by vm.state.collectAsState();var visible by remember{mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))}
 val permissions=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){ grants->if(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) && grants.values.any{it})vm.locate() }
 DisposableEffect(owner){val observer=LifecycleEventObserver{_,event->when(event){Lifecycle.Event.ON_RESUME->visible=true;Lifecycle.Event.ON_PAUSE->{visible=false;vm.stop()};else->Unit}};owner.lifecycle.addObserver(observer);onDispose{owner.lifecycle.removeObserver(observer);vm.stop()}}
 var resources by remember{mutableStateOf(readFieldResources(context))}
 LaunchedEffect(visible){if(visible)while(true){vm.refresh();resources=readFieldResources(context);delay(15000)}}
 LaunchedEffect(resources.restricted){if(resources.restricted)vm.stopLocation()}
 FieldResourcePanel(resources)
 Text("MODO PASSEIO",style=MaterialTheme.typography.headlineSmall)
 Wheel(WheelState.IDLE,Modifier.size(96.dp))
 Text("Olá, senhor Lucas • roda estática")
 Text("Bateria: ${s.battery.percent?.let{"$it%"}?:"indisponível"}${if(s.battery.charging) " • carregando" else ""}")
 if(FieldPolicy.lowBattery(s.battery.percent,s.battery.charging))Text("Bateria baixa. Reduza brilho, desligue sensores dispensáveis e procure recarregar.",color=MaterialTheme.colorScheme.error)
 OutlinedButton({vm.refresh()}){Text("Atualizar bateria")}
 Row{Checkbox(s.discreet,{vm.discreet(it)});Text("Modo discrição",Modifier.padding(top=12.dp))}
 Button(onClick={if(context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED || context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)vm.locate() else permissions.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION))},enabled=!s.busy&&!resources.restricted){Text("Consultar minha localização")}
 Text(s.status)
 s.location?.let{loc->if(s.discreet)Text("Coordenadas ocultas") else {Text(String.format(Locale.US,"%.5f, %.5f",loc.latitude,loc.longitude));Text("Precisão estimada: ${loc.accuracy.toInt()} m")}}
 FieldSafetyScreen(s.location,s.discreet)
 if(!resources.restricted){FieldMotionScreen(battery=s.battery.percent,discreet=s.discreet)
 FieldOcrScreen(discreet=s.discreet)} else Text("Câmera e movimento temporariamente indisponíveis.")
 FieldLifeScreen(discreet=s.discreet)
 Text("Sem histórico de localização ou envio de dados. Pare em local seguro para usar a tela.")
 Button({vm.stop();onExit()}){Text("Sair do Modo Passeio")}
}
