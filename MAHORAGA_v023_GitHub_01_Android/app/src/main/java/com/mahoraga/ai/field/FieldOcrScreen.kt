package com.mahoraga.ai.field
import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PersistableBundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
@Composable fun FieldOcrScreen(discreet:Boolean,vm:FieldOcrViewModel=viewModel()){
 val context=LocalContext.current
 var explain by remember{mutableStateOf(false)}
 var confirmSave by remember{mutableStateOf(false)}
 val memory=remember{context.getSharedPreferences("field_ocr_notes",Context.MODE_PRIVATE)}
 var saved by remember{mutableStateOf(false)}
 val camera=rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()){ bitmap ->
  if(bitmap!=null && !readFieldResources(context).restricted)vm.read(bitmap) else vm.notice("Captura cancelada.")
 }
 fun launchCamera(){if(readFieldResources(context).restricted){vm.notice("Aparelho quente. Aguarde.");return};try{camera.launch(null)}catch(e:Exception){vm.notice("Câmera indisponível.")}}
 val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->if(granted)launchCamera() else vm.notice("Permissão recusada. Nenhuma foto capturada.")}
 DisposableEffect(Unit){onDispose{vm.clear()}}
 Text("Leitura na rua",style=MaterialTheme.typography.titleLarge)
 Button(onClick={explain=true},enabled=!vm.busy){Text("Ler texto na rua")}
 if(explain)AlertDialog(onDismissRequest={explain=false},title={Text("Acesso à câmera")},text={Text("A câmera será aberta somente para fotografar o texto. O OCR usa ML Kit local. Nenhuma imagem será enviada pelo Mahoraga. Você pode cancelar na câmera.")},confirmButton={TextButton({explain=false;if(context.checkSelfPermission(Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)launchCamera() else permission.launch(Manifest.permission.CAMERA)}){Text("Continuar")}},dismissButton={TextButton({explain=false}){Text("Cancelar")}})
 Text(vm.status)
 if(vm.busy)CircularProgressIndicator()
 if(vm.text.isNotBlank()){
  if(discreet)Text("Texto oculto pelo modo discrição.") else SelectionContainer{Text(vm.text)}
  Button(onClick={val clip=ClipData.newPlainText("Texto OCR",vm.text);if(Build.VERSION.SDK_INT>=24)clip.description.extras=PersistableBundle().apply{putBoolean("android.content.extra.IS_SENSITIVE",true)};(context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip);vm.notice("Texto copiado.")},enabled=FieldOcrPolicy.canExport(vm.text,discreet)){Text("Copiar texto")}
  OutlinedButton(onClick={confirmSave=true},enabled=FieldOcrPolicy.canExport(vm.text,discreet)){Text("Salvar na memória local")}
 }
 if(confirmSave)AlertDialog(onDismissRequest={confirmSave=false},title={Text("Salvar texto?")},text={Text("Salva apenas uma nota no armazenamento privado do aplicativo, sem criptografia adicional. Substitui a nota anterior. Não salve dados pessoais ou documentos RH.")},confirmButton={TextButton({confirmSave=false;if(FieldOcrPolicy.canExport(vm.text,discreet)){memory.edit().putString("note",vm.text).apply();vm.notice("Nota salva localmente.")}}){Text("Salvar")}},dismissButton={TextButton({confirmSave=false}){Text("Cancelar")}})
 OutlinedButton({vm.clear();saved=false}){Text("Descartar texto / cancelar leitura")}
 OutlinedButton({saved=!saved},enabled=!discreet){Text(if(saved)"Ocultar nota salva" else "Ver nota salva")}
 if(saved&&!discreet)Text(memory.getString("note",null)?:"Nenhuma nota salva.")
 OutlinedButton({memory.edit().remove("note").apply();saved=false;vm.notice("Nota apagada.")}){Text("Apagar nota local")}
}
