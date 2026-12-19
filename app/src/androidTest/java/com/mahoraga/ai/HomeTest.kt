package com.mahoraga.ai

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class HomeTest {
 @get:Rule val rule=createAndroidComposeRule<MainActivity>()
 @Test fun greeting(){rule.onNodeWithText("Olá, senhor Lucas").assertIsDisplayed()}
 @Test fun nexusNavigation(){
  rule.onNodeWithText("NEXUS").performClick()
  rule.onNodeWithText("Central de inteligência").assertIsDisplayed()
  rule.onNodeWithText("Token do serviço local").assertDoesNotExist()
  rule.onNodeWithText("‹ Início").performClick()
  rule.onNodeWithText("Olá, senhor Lucas").assertIsDisplayed()
 }
 @Test fun compactChat(){
  rule.onNodeWithText("Chat").performClick()
  rule.onNodeWithText("Mensagem").assertIsDisplayed()
  rule.onNodeWithText("Autorizo eventual cobrança desta consulta.").assertDoesNotExist()
 }
 @Test fun toolsNavigation(){
  rule.onNodeWithText("Menu").performClick()
  rule.onAllNodesWithText("Dia a dia")[0].assertIsDisplayed()
  rule.onNodeWithText("Trabalho").assertIsDisplayed()
  rule.onNodeWithText("Buscar ferramenta").performTextInput("Guardian")
  rule.onNodeWithText("Guardian").assertIsDisplayed()
  rule.onNodeWithText("Trabalho").assertDoesNotExist()
 }
 @Test fun routineForm(){
  rule.onAllNodesWithText("Rotina")[0].performClick()
  rule.onNodeWithText("+ Nova atividade").performClick()
  rule.onNodeWithText("O que precisa fazer?").assertIsDisplayed()
  rule.onNodeWithText("Cancelar").performClick()
  rule.onNodeWithText("O que precisa fazer?").assertDoesNotExist()
 }
}
