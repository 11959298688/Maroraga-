package com.mahoraga.ai.nexus

import com.mahoraga.ai.ui.BrowserSearch
import org.junit.Assert.*
import org.junit.Test

/** Ports critical standalone JVM checks to the Gradle JUnit task. No network. */
class NexusConversationRegressionTest {
 @Test fun dispatchRequiresBothRemoteApprovals() {
  assertEquals(ChatDispatch.Mode.LOCAL, ChatDispatch.decide("Olá", "", false, false))
  assertEquals(ChatDispatch.Mode.ONLINE, ChatDispatch.decide("Olá", "", true, true))
  assertEquals(ChatDispatch.Mode.NEED_CONSENT, ChatDispatch.decide("Olá", "", true, false))
  assertEquals(ChatDispatch.Mode.NEED_CONSENT, ChatDispatch.decide("Olá", "", false, true))
  assertEquals(ChatDispatch.Mode.BLOCKED, ChatDispatch.decide("Olá", "Meu RH", true, true))
  assertEquals(ChatDispatch.Mode.INVALID, ChatDispatch.decide("Olá", "x".repeat(2001), true, true))
 }
 @Test fun contextIsReviewedAndBounded() {
  assertNull(DialogueHistory.append("", "Kotlin", false))
  assertNull(DialogueHistory.append("", "Meu RH", true))
  assertNull(DialogueHistory.append("x".repeat(1999), "y", true))
  assertEquals("Kotlin\n---\nfunções", DialogueHistory.append("Kotlin", "funções", true))
  assertNull(CoreDialogue.prepare("Continue", true, false, "Kotlin"))
  assertNull(CoreDialogue.prepare("Continue", true, true, "Meu RH"))
  assertTrue(CoreDialogue.prepare("Continue", true, true, "Kotlin")?.texto?.contains("Kotlin") == true)
 }
 @Test fun browserQueryDoesNotExecuteNetwork() {
  assertEquals("https://www.google.com/search?q=a%26b%3D%23c", BrowserSearch.prepare("a&b=#c", true))
  assertNull(BrowserSearch.prepare("teste", false))
  assertNull(BrowserSearch.prepare("TOTVS", true))
  assertNull(BrowserSearch.prepare("a\nb", true))
 }
}
