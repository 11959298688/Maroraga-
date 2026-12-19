package com.mahoraga.ai
import android.os.Bundle
import com.mahoraga.ai.field.FieldScreen
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import com.mahoraga.ai.service.OverlayService
import com.mahoraga.ai.service.VoiceSession
import com.mahoraga.ai.service.VoiceService
import com.mahoraga.ai.data.MemoryDb
import com.mahoraga.ai.data.Procedure
import android.content.Intent
import android.provider.Settings
import android.media.AudioManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mahoraga.ai.ui.*
import com.mahoraga.ai.data.Prefs
import com.mahoraga.ai.service.MahoragaAccessibilityService
import kotlinx.coroutines.launch
class MainActivity: ComponentActivity() {
 private var voiceSession:VoiceSession?=null
 private var overlayAllowed by mutableStateOf(false)
 override fun onResume(){super.onResume();overlayAllowed=Settings.canDrawOverlays(this)}
 private val mic=registerForActivityResult(ActivityResultContracts.RequestPermission()){if(it)startVoice()}
 private fun startVoice(){runCatching{startForegroundService(Intent(this,VoiceService::class.java))}}
 private val bluetooth=registerForActivityResult(ActivityResultContracts.RequestPermission()){}
 private val notifications=registerForActivityResult(ActivityResultContracts.RequestPermission()){}
 override fun onStop(){voiceSession?.close();voiceSession=null;super.onStop()}
 @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); val prefs=Prefs(this); val db=MemoryDb.open(this)
 setContent {
  MahoragaTheme {
   val state by WheelBus.state.collectAsState(); var status by remember { mutableStateOf("Aguardando comando") }; var page by rememberSaveable { mutableStateOf("Início") }; var returnPage by rememberSaveable { mutableStateOf("Início") }
   val voiceStatus by VoiceService.status.collectAsState(); val tone by prefs.tom.collectAsState(initial="Calmo"); val voice by prefs.voiceProfile.collectAsState(initial="Marquês"); val last by prefs.lastProcedure.collectAsState(initial="Nenhum"); val scope=rememberCoroutineScope()
   fun navigate(name:String){
    if(page==name)return
    if(name in listOf("FIELD","Discreto")){stopService(Intent(this@MainActivity,OverlayService::class.java));stopService(Intent(this@MainActivity,VoiceService::class.java))}
    returnPage=if(page=="Ferramentas"||page=="Chat")page else "Início"
    if(name=="Início")returnPage="Início"
    page=name
   }
   fun goBack(){page=returnPage;returnPage="Início"}
   BackHandler(enabled=page!="Início"){goBack()}
   val pageScroll=key(page){rememberScrollState()}
   val wide = calculateWindowSizeClass(this@MainActivity).widthSizeClass == WindowWidthSizeClass.Expanded
   Surface(Modifier.fillMaxSize()) {
    ResponsiveShell(wide,page,onOpen={navigate(it)}) {
     if(page=="Chat"){ChatScreen(onBack={goBack()},onNexus={navigate("NEXUS")},onRoutine={navigate("Rotina")},onTools={navigate("Ferramentas")},backLabel=if(returnPage=="Início")"‹ Início" else "‹ Voltar")}
     else Column(Modifier.fillMaxSize().statusBarsPadding().then(if(page in listOf("FIELD","Discreto")) Modifier.navigationBarsPadding() else Modifier)){
      if(page!="Início"){
       Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
        TextButton(onClick={goBack()}){Text(if(returnPage=="Início")"‹ Início" else "‹ Voltar")}
        Text(displayPage(page),style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f))
        if(page !in listOf("FIELD","Discreto")) MahoragaWheel(state,Modifier.size(34.dp),animated=false)
       }
       HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
      }
      Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(pageScroll).padding(horizontal=14.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
       if(page=="Início"){HomeScreen(state, externalNavigation=true, onOpen={navigate(it)})}else{
    if(page=="FIELD") { FieldScreen(onExit={page="Início"}) }

    if(page in listOf("Trabalho","Estudos","Estúdio Criativo")) { GlassPanel(Modifier.fillMaxWidth()){Text("Em desenvolvimento",color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.titleMedium);Text("Este módulo ainda não executa ações externas.");Spacer(Modifier.height(8.dp));OutlinedButton({navigate("Chat")}){Text("Abrir chat")}} }
    if(page=="Configurações") { Text("Voz: $voice (síntese depende do aparelho)"); Text(if(overlayAllowed) "Sobreposição: permitida" else "Sobreposição: não permitida"); OutlinedButton({startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))}){Text("Gerenciar permissão de sobreposição")}; Button({if(Settings.canDrawOverlays(this@MainActivity)){runCatching{startForegroundService(Intent(this@MainActivity,OverlayService::class.java))}.onSuccess{status="Ativação solicitada"}.onFailure{status="Não foi possível solicitar a roda"}} else {overlayAllowed=false;status="Autorize sobreposição"}}){Text("Ativar roda flutuante")}; Button({stopService(Intent(this@MainActivity,OverlayService::class.java))}){Text("Parar roda")}; if(android.os.Build.VERSION.SDK_INT>=33) Button({notifications.launch(android.Manifest.permission.POST_NOTIFICATIONS)}){Text("Autorizar notificações")}; Text(voiceStatus); Button({if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED)startVoice() else mic.launch(android.Manifest.permission.RECORD_AUDIO)}){Text("Ouvir comando agora")}; Button({stopService(Intent(this@MainActivity,VoiceService::class.java))}){Text("Parar voz")}; if(android.os.Build.VERSION.SDK_INT>=31) Button({bluetooth.launch(android.Manifest.permission.BLUETOOTH_CONNECT)}){Text("Autorizar fone Bluetooth")}; Text("Tom: $tone"); listOf("Calmo","Amigável","Profissional","Direto").forEach { t -> TextButton({scope.launch{prefs.setTom(t)}}){Text(t)} }; Button({scope.launch{prefs.setVoice(if(voice=="Marquês") "Natural" else "Marquês")}}){Text("Alternar perfil")}; Button({startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}){Text("Autorizar acessibilidade")}; Text("A leitura de tela está limitada ao laboratório. Revogue o acesso nas configurações do Android."); Button({scope.launch{prefs.clear()}}){Text("Limpar preferências")} }
    if(page=="Ferramentas"){ToolsScreen(onOpen={navigate(it)})}
    if(page=="NEXUS") { NexusScreen() }
    if(page=="Pesquisa") { ResearchScreen { navigate("NEXUS") } }
    if(page=="Rotina") { RoutineScreen() }
    if(page=="Evolução") { EvolutionScreen() }
    if(page=="Discreto") { GhostScreen({page="Início"},{page="Chat"}) }
    if(page=="GUARDIAN") { GuardianScreen() }
    if(page=="Lab") {
     WheelState.entries.forEach { s -> TextButton({WheelBus.update(s)}){Text(s.label)} }
     Button({status=if(MahoragaAccessibilityService.active!=null) "Serviço conectado" else "Ative o serviço nas configurações"}){Text("Verificar serviço")}
     Button({status=MahoragaAccessibilityService.active?.inspectDemo()?.take(12)?.joinToString("\n") ?: "Serviço indisponível"}){Text("Ler tela do laboratório")}
     Button({status=if(MahoragaAccessibilityService.active?.clickDemo("Botão de teste")==true) "Clique solicitado" else "Clique não executado"}){Text("Solicitar clique de teste")}
     Button({status="Botão acionado"; scope.launch{prefs.rememberVerifiedDemo("Botão de teste acionado");db.procedures().add(Procedure(label="Botão de teste acionado",appPackage=packageName,steps="Clique explícito",selectors="Botão de teste",success=true))}}){Text("Botão de teste")}
     Button({status=if(MahoragaAccessibilityService.active?.home()==true) "Home aceito" else "Home indisponível"}){Text("Home")}
     Button({status=if(MahoragaAccessibilityService.active?.back()==true) "Voltar aceito" else "Voltar indisponível"}){Text("Voltar")}
     Button({status=if(MahoragaAccessibilityService.active?.recent()==true) "Recentes aceito" else "Recentes indisponível"}){Text("Recentes")}
     Button({val a=getSystemService(AudioManager::class.java); val stream=AudioManager.STREAM_MUSIC; runCatching{a.setStreamVolume(stream,a.getStreamMaxVolume(stream)/2,0)}; status="Volume atual: ${a.getStreamVolume(stream)} / ${a.getStreamMaxVolume(stream)}"}){Text("Volume de mídia: 50%")}
     Button({window.attributes=window.attributes.apply{screenBrightness=.2f};status="Brilho desta janela: 20%"}){Text("Brilho local: 20%")}
     Button({startActivity(Intent(Settings.ACTION_SETTINGS))}){Text("Abrir configurações Android")}
     Text("Último procedimento: $last")
    }; if(page in listOf("Configurações","Lab")) Text(status)
    }
   } } } }
  }
 }
 }
}
