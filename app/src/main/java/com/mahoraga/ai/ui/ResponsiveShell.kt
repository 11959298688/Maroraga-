package com.mahoraga.ai.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val primaryDestinations = listOf("Início", "Chat", "Rotina", "NEXUS")
private val extraDestinations = listOf("Pesquisa", "Evolução", "Trabalho", "Estudos",
 "Estúdio Criativo", "FIELD", "Discreto", "GUARDIAN", "Configurações", "Lab")
internal fun displayPage(name:String) = when(name) {
 "FIELD" -> "Modo passeio"
 "Discreto" -> "Modo discreto"
 "GUARDIAN" -> "Guardian"
 "Lab" -> "Laboratório"
 else -> name
}

@Composable internal fun NavGlyph(name:String, tint:Color, modifier:Modifier=Modifier.size(24.dp)) {
 Canvas(modifier) {
  val k = size.minDimension / 24f
  fun p(x:Float,y:Float)=Offset(x*k,y*k)
  fun line(x:Float,y:Float,a:Float,b:Float) = drawLine(tint,p(x,y),p(a,b),1.7f*k,StrokeCap.Round)
  when(name) {
   "Início" -> {
    drawPath(Path().apply {moveTo(3*k,11*k);lineTo(12*k,3*k);lineTo(21*k,11*k);lineTo(19*k,11*k);lineTo(19*k,21*k);lineTo(5*k,21*k);lineTo(5*k,11*k)},tint,style=Stroke(1.7f*k))
    line(10f,21f,10f,15f);line(10f,15f,14f,15f);line(14f,15f,14f,21f)
   }
   "Chat" -> {
    drawRoundRect(tint,p(3f,4f),Size(18*k,14*k),CornerRadius(4*k),style=Stroke(1.7f*k))
    line(7f,18f,7f,21f);line(7f,21f,12f,18f);line(7f,9f,17f,9f);line(7f,13f,14f,13f)
   }
   "Rotina" -> {
    drawRoundRect(tint,p(3f,5f),Size(18*k,16*k),CornerRadius(3*k),style=Stroke(1.7f*k))
    line(3f,10f,21f,10f);line(7f,3f,7f,7f);line(17f,3f,17f,7f)
    line(8f,15f,11f,18f);line(11f,18f,17f,13f)
   }
   "NEXUS" -> {
    drawCircle(tint,4*k,p(12f,12f),style=Stroke(1.7f*k))
    repeat(6){i->val a=i*Math.PI/3; val x=12f+9f*kotlin.math.cos(a).toFloat();val y=12f+9f*kotlin.math.sin(a).toFloat()
     line(12f+4f*kotlin.math.cos(a).toFloat(),12f+4f*kotlin.math.sin(a).toFloat(),x,y);drawCircle(tint,1.6f*k,p(x,y))}
   }
   "Mais" -> { listOf(5f,12f,19f).forEach { drawCircle(tint,1.8f*k,p(it,12f)) } }
   else -> { drawCircle(tint,8*k,p(12f,12f),style=Stroke(1.7f*k));line(12f,8f,12f,16f);line(8f,12f,16f,12f) }
  }
 }
}

@Composable fun ResponsiveShell(wide:Boolean,page:String,onOpen:(String)->Unit,content:@Composable ()->Unit) {
 if(wide) {
  Row(Modifier.fillMaxSize().systemBarsPadding()) {
   Surface(color=MaterialTheme.colorScheme.surface,modifier=Modifier.width(208.dp).fillMaxHeight()) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
     Text("MAHORAGA AI",style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.primary)
     Spacer(Modifier.height(12.dp))
     (primaryDestinations+extraDestinations).forEach { name ->
      NavigationDrawerItem(label={Text(displayPage(name))},selected=page==name,onClick={onOpen(name)},icon={NavGlyph(name,if(page==name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)})
     }
    }
   }
   Box(Modifier.weight(1f).fillMaxHeight()){content()}
  }
 } else {
  Column(Modifier.fillMaxSize()) {
   Box(Modifier.weight(1f).fillMaxWidth()){content()}
   if(page !in listOf("Chat","Discreto","FIELD")) {
     NavigationBar(containerColor=MaterialTheme.colorScheme.surface,tonalElevation=0.dp) {
     primaryDestinations.forEach { name ->
      NavigationBarItem(selected=page==name,onClick={onOpen(name)},
       icon={NavGlyph(name,if(page==name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)},
       label={Text(name)},alwaysShowLabel=true)
     }
     NavigationBarItem(selected=page=="Ferramentas"||page in extraDestinations,onClick={onOpen("Ferramentas")},
      icon={NavGlyph("Mais",if(page=="Ferramentas"||page in extraDestinations) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)},label={Text("Menu")})
    }
   }
  }
 }
}

@Composable fun ToolsScreen(onOpen:(String)->Unit){
 var query by remember{mutableStateOf("")}
 var category by remember{mutableStateOf("Todos")}
 val groups=listOf(
  "Dia a dia" to listOf("Rotina" to "Atividades e horários","Trabalho" to "Em preparação","Estudos" to "Em preparação"),
  "Projetos" to listOf("Pesquisa" to "Consulta e fontes","Estúdio Criativo" to "Em preparação","Evolução" to "Procedimentos registrados"),
  "Assistente" to listOf("NEXUS" to "Inteligência","FIELD" to "Sensores e localização","Discreto" to "Ocultar conteúdo","GUARDIAN" to "Diagnóstico e segurança"),
  "Ajustes" to listOf("Configurações" to "Preferências e permissões","Lab" to "Testes técnicos")
 )
 OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),placeholder={Text("Buscar ferramenta")},singleLine=true,trailingIcon={if(query.isNotBlank())TextButton({query=""}){Text("Limpar")}})
 Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){
  (listOf("Todos")+groups.map{it.first}).forEach{label->FilterChip(selected=category==label,onClick={category=label},label={Text(label)})}
 }
 val filtered=groups.filter{category=="Todos"||category==it.first}.map{(label,items)->label to items.filter{(name,desc)->(displayPage(name)+" "+desc).contains(query.trim(),ignoreCase=true)}}.filter{it.second.isNotEmpty()}
 if(filtered.isEmpty())Text("Nenhuma ferramenta encontrada.",style=MaterialTheme.typography.bodyMedium)
 filtered.forEach{(label,items)->
  Text(label,style=MaterialTheme.typography.titleSmall,color=MaterialTheme.colorScheme.primary)
  Surface(shape=MaterialTheme.shapes.medium,color=MaterialTheme.colorScheme.surface){
   Column{
    items.forEachIndexed{index,(name,description)->
     if(index>0)HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
     Row(Modifier.fillMaxWidth().heightIn(min=52.dp).clickable{onOpen(name)}.padding(horizontal=12.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
      NavGlyph(name,MaterialTheme.colorScheme.primary,Modifier.size(21.dp))
      Column(Modifier.weight(1f)){
       Text(displayPage(name),style=MaterialTheme.typography.bodyMedium)
       Text(description,style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Text("›",color=MaterialTheme.colorScheme.primary)
     }
    }
   }
  }
 }
}
