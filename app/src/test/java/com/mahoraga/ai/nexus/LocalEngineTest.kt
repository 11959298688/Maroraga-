package com.mahoraga.ai.nexus
import org.junit.Assert.*
import org.junit.Test

class LocalEngineTest {
 @Test fun consentAndTextBounds() {
  assertTrue(LocalEngine.eligible("Olá", "contexto", true))
  assertFalse(LocalEngine.eligible("Olá", "", false))
  assertFalse(LocalEngine.eligible(" ", "", true))
  assertFalse(LocalEngine.eligible("a".repeat(4001), "", true))
  assertFalse(LocalEngine.eligible("Olá", "a".repeat(2001), true))
 }
 @Test fun rejectsRhInPromptOrContext() {
  assertFalse(LocalEngine.eligible("Meu R\u200bH", "", true))
  assertFalse(LocalEngine.eligible("Olá", "espelho de ponto", true))
 }
 @Test fun strictToken() {
  assertTrue(LocalEngine.validToken("a".repeat(32)))
  assertFalse(LocalEngine.validToken("a".repeat(31)))
  assertFalse(LocalEngine.validToken("a".repeat(32)+"\r\nX"))
 }
}
