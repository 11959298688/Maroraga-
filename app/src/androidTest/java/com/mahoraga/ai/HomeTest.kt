package com.mahoraga.ai

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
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
}
