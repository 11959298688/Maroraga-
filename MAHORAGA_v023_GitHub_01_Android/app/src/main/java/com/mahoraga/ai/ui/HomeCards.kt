package com.mahoraga.ai.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
val homeModules=listOf("Trabalho" to "Meu RH e organização profissional", "Estudos" to "Cursos e faculdade", "Pesquisa" to "Informações e fontes", "Rotina" to "Compromissos e hábitos", "Estúdio Criativo" to "Imagens e projetos")
@Composable fun HomeCards(onOpen:(String)->Unit){
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
  homeModules.forEachIndexed { index,(name,description)->
   Card(onClick={onOpen(name)},modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){
    Row(Modifier.padding(16.dp),horizontalArrangement=Arrangement.spacedBy(14.dp)){
     Text("0${index+1}",color=MaterialTheme.colorScheme.secondary,style=MaterialTheme.typography.labelLarge)
     Column(Modifier.weight(1f)){Text(name,color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.titleMedium);Text(description,style=MaterialTheme.typography.bodyMedium)}
     Text("›",color=MaterialTheme.colorScheme.primary)
    }
   }
  }
 }
}
