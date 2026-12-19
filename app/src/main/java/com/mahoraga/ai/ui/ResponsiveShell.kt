package com.mahoraga.ai.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
private val destinations=listOf("Início","Chat","Pesquisa","Rotina","Evolução","Configurações","Discreto","FIELD","NEXUS","GUARDIAN","Lab")
@Composable fun ResponsiveShell(wide:Boolean,page:String,onOpen:(String)->Unit,content:@Composable ()->Unit){
 if(wide){ Row(Modifier.fillMaxSize().systemBarsPadding()){
  Column(Modifier.width(172.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(8.dp)){
   Text("MAHORAGA AI",color=MaterialTheme.colorScheme.primary)
   destinations.forEach { name -> TextButton(onClick={onOpen(name)},modifier=Modifier.fillMaxWidth()){Text(name,color=if(page==name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)} }
  }
  Box(Modifier.weight(1f).fillMaxHeight()){content()}
 }}else{Column(Modifier.fillMaxSize()){
  Box(Modifier.weight(1f).fillMaxWidth()){content()}
  if(page!="Chat" && page!="Discreto" && page!="FIELD"){
   var more by remember { mutableStateOf(false) }
   NavigationBar(Modifier.navigationBarsPadding()){
    listOf("Início","Chat","Rotina","Evolução").forEach { name -> NavigationBarItem(selected=page==name,onClick={onOpen(name)},icon={Text(name.take(1))},label={Text(name)}) }
    Box { TextButton({more=true}){Text("Mais")}; DropdownMenu(more,{more=false}){destinations.drop(2).filter{it !in listOf("Rotina","Evolução")}.forEach{name->DropdownMenuItem(text={Text(name)},onClick={more=false;onOpen(name)})}} }
   }
  }
 }}
}
