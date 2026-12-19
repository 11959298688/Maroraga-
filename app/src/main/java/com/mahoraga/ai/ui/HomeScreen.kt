package com.mahoraga.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val gold=Color(0xFFE9C875)
private val cyan=Color(0xFF00E5FF)
private val panel=Color(0xFF18232C)
@Composable fun HomeScreen(state:WheelState,externalNavigation:Boolean=false,onOpen:(String)->Unit) {
 BoxWithConstraints(Modifier.fillMaxWidth()) {
  val wide=maxWidth>=720.dp
  Column(verticalArrangement=Arrangement.spacedBy(14.dp)) {
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
    Text("MAHORAGA AI",color=gold,fontSize=21.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
    TextButton(onClick={onOpen("Configurações")}){Text("Ajustes")}
   }
   HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
   if(wide){Row(horizontalArrangement=Arrangement.spacedBy(20.dp)){
    if(!externalNavigation) Column(Modifier.width(160.dp)){SacredNavigation(onOpen)}
    Column(Modifier.weight(1f)){SacredCore(state,onOpen)}
    Column(Modifier.weight(1f)){SacredCards(onOpen); GlassPanel { Text("Rotina • Pesquisa • Evolução",color=gold); listOf("Rotina","Pesquisa","Evolução").forEach { n -> TextButton({onOpen(n)}){Text(n)} } }}
   }}else{
    SacredCore(state,onOpen); SacredCards(onOpen); if(!externalNavigation){SacredNavigation(onOpen); HomeBottomBar(onOpen)}
   }
  }
 }
}
@Composable private fun SacredCore(state:WheelState,onOpen:(String)->Unit){
 GlassPanel(Modifier.fillMaxWidth()){
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
   Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)){
    Text("Olá, senhor Lucas",color=gold,fontSize=22.sp,fontWeight=FontWeight.SemiBold)
    Text("Como posso ajudar?",style=MaterialTheme.typography.bodyMedium)
    Text("Roda: "+state.label,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
   }
   MahoragaWheel(state,Modifier.size(80.dp),onAdapted={if(WheelBus.state.value==WheelState.ADAPT) WheelBus.update(WheelState.IDLE)})
  }
  Button(onClick={onOpen("Chat")},modifier=Modifier.fillMaxWidth()){NavGlyph("Chat",MaterialTheme.colorScheme.onPrimary);Spacer(Modifier.width(8.dp));Text("Conversar com Mahoraga")}
  TextButton(onClick={onOpen("NEXUS")},modifier=Modifier.fillMaxWidth()){Text("Configurar inteligência")}
 }
}
@Composable private fun SacredCards(onOpen:(String)->Unit){
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
  Text("Acesso rápido",style=MaterialTheme.typography.titleMedium)
  listOf(listOf("Rotina" to "Atividades","Pesquisa" to "Fontes"),listOf("FIELD" to "GPS e segurança","Discreto" to "Ocultar conteúdo")).forEach{pair->
   Row(Modifier.height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(8.dp)){pair.forEach{(name,desc)->MahoragaCard(displayPage(name),desc,Modifier.weight(1f).fillMaxHeight()){onOpen(name)}}}
  }
  OutlinedButton(onClick={onOpen("Ferramentas")},modifier=Modifier.fillMaxWidth()){Text("Todas as ferramentas")}
 }
}
@Composable private fun MahoragaCard(name:String,desc:String,modifier:Modifier,onClick:()->Unit){
 val shape=RoundedCornerShape(12.dp)
 Column(modifier.border(1.dp,Brush.linearGradient(listOf(gold.copy(alpha=.8f),Color(0xFF34434D),gold.copy(alpha=.45f))),shape).background(Brush.verticalGradient(listOf(panel.copy(alpha=.82f),Color(0xFF101820).copy(alpha=.72f))),shape).clickable(onClick=onClick).padding(13.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){Text(name,Modifier.weight(1f),color=gold,fontWeight=FontWeight.SemiBold,fontSize=14.sp);Text("›",color=gold,fontSize=19.sp)}
  Text(desc,color=Color(0xFFBCC6CE),fontSize=13.sp)
 }
}
@Composable private fun SacredNavigation(onOpen:(String)->Unit){
 Column {
  HorizontalDivider(color=gold.copy(alpha=.3f))
  listOf("Configurações","NEXUS","GUARDIAN","Lab","Discreto","Chat","Pesquisa","Rotina","Evolução","FIELD").chunked(2).forEach { pair -> Row(Modifier.fillMaxWidth()){pair.forEach{ name -> TextButton(onClick={onOpen(name)},modifier=Modifier.weight(1f)){Text(name,fontSize=12.sp)}}} }
 }
}

@Composable fun StatusBadge(label:String, color:Color=cyan){
 Text(label,color=color,fontSize=11.sp,modifier=Modifier.border(1.dp,color.copy(alpha=.45f),RoundedCornerShape(8.dp)).padding(horizontal=8.dp,vertical=4.dp))
}
@Composable fun GlassPanel(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit){
 val shape=RoundedCornerShape(12.dp)
 Column(modifier.background(panel.copy(alpha=.72f),shape).border(1.dp,Brush.linearGradient(listOf(gold.copy(alpha=.65f),cyan.copy(alpha=.25f))),shape).padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp),content=content)
}
@Composable private fun HomeBottomBar(onOpen:(String)->Unit){
 GlassPanel(Modifier.fillMaxWidth()){
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){
   listOf("Início" to "Início","Chat" to "Chat","Rotina" to "Rotina","Evolução" to "Evolução","Ajustes" to "Configurações").forEach{(label,target)->
    Text(label,Modifier.weight(1f).clickable{onOpen(target)}.padding(vertical=12.dp),color=if(target=="Início")gold else Color.LightGray,fontSize=11.sp,textAlign=TextAlign.Center)
   }
  }
 }
}
