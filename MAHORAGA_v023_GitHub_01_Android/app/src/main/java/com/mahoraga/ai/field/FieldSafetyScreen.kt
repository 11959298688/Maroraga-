package com.mahoraga.ai.field
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.SystemClock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
@Composable fun FieldSafetyScreen(location:Location?,discreet:Boolean){
 val context=LocalContext.current;val owner=LocalLifecycleOwner.current
 val store=remember{FieldSafetyStore(context)}
 var contact by remember{mutableStateOf(store.contact())};var edit by remember{mutableStateOf("")};var configuring by remember{mutableStateOf(false)}
 var review by remember{mutableStateOf(false)};var status by remember{mutableStateOf("")};var logs by remember{mutableStateOf(store.events())};var showLogs by remember{mutableStateOf(false)}
 fun record(event:String){store.record(event);logs=store.events()}
 fun authorized()=context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED || context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
 fun draft(confirmed:Boolean):String? {val loc=location?:return null;return FieldSafetyPolicy.message(contact,loc.latitude,loc.longitude,(SystemClock.elapsedRealtimeNanos()-loc.elapsedRealtimeNanos)/1000000,authorized(),confirmed)}
 DisposableEffect(owner){val observer=LifecycleEventObserver{_,e->if(e==Lifecycle.Event.ON_PAUSE){review=false;configuring=false;edit="";showLogs=false}};owner.lifecycle.addObserver(observer);onDispose{owner.lifecycle.removeObserver(observer)}}
 Text("Segurança na rua",style=MaterialTheme.typography.titleLarge)
 Text("SOS não substitui serviços de emergência. Nenhum envio automático.")
 Text(if(contact.isBlank())"Contato não configurado" else if(discreet)"Contato configurado (oculto)" else "Contato: $contact")
 OutlinedButton({edit=contact;configuring=true},enabled=!discreet){Text("Configurar contato")}
 OutlinedButton({store.remove();contact="";review=false;status="Contato removido."}){Text("Remover contato")}
 Button({if(discreet)status="Desative discrição em local seguro para revisar o SOS." else if(draft(true)==null)status="Configure contato e consulte localização recente (até 2 minutos)." else review=true},colors=ButtonDefaults.buttonColors(containerColor=MaterialTheme.colorScheme.error,contentColor=MaterialTheme.colorScheme.onError)){Text("SOS — revisar mensagem")}
 OutlinedButton({record("SIMULACAO");status="Teste local concluído. Nenhum aplicativo de mensagens aberto."}){Text("Simular SOS sem envio")}
 Text(status)
 if(configuring&&!discreet)AlertDialog(onDismissRequest={configuring=false;edit=""},title={Text("Contato de confiança")},text={OutlinedTextField(edit,{edit=it},label={Text("Telefone com DDD ou código do país")},singleLine=true)},confirmButton={TextButton({if(store.save(edit)){contact=store.contact();configuring=false;edit="";status="Contato salvo localmente."}else status="Telefone inválido."}){Text("Salvar contato")}},dismissButton={TextButton({configuring=false;edit=""}){Text("Cancelar")}})
 if(review&&!discreet)AlertDialog(onDismissRequest={review=false;record("CANCELADO")},title={Text("Confirmar abertura de SMS")},text={Text("Para: $contact\n\n${draft(true)?:"Localização expirada ou indisponível."}\n\nRevise novamente no aplicativo de mensagens antes de enviar. Pode haver cobrança da operadora.")},confirmButton={TextButton({review=false;val message=draft(true);if(message==null||!owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)){status="SOS bloqueado: consulte localização novamente.";record("FALHA")}else try{context.startActivity(Intent(Intent.ACTION_SENDTO,Uri.fromParts("smsto",contact,null)).putExtra("sms_body",message));record("RASCUNHO_ABERTO");status="Aplicativo de mensagens aberto. Envio não verificado."}catch(e:Exception){record("FALHA");status="Aplicativo de mensagens indisponível."}}){Text("Abrir SMS")}},dismissButton={TextButton({review=false;record("CANCELADO")}){Text("Cancelar")}})
 OutlinedButton({showLogs=!showLogs},enabled=!discreet){Text("Ver eventos locais")}
 if(showLogs&&!discreet)Text(logs.joinToString("\n").ifBlank{"Sem eventos."})
 OutlinedButton({store.clear();logs=emptyList();showLogs=false}){Text("Apagar eventos")}
}
