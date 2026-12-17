package com.mahoraga.ai.domain
import org.junit.Test
import org.junit.Assert.*
class VoiceCommandsTest {
 @Test fun wake(){assertTrue(VoiceCommands.invoked("Mahoraga"));assertTrue(VoiceCommands.invoked("Tesouro sagrado, Mahoraga!"))}
 @Test fun reject(){assertFalse(VoiceCommands.invoked("não chame Mahoraga"));assertFalse(VoiceCommands.invoked("Mahoragaz"))}
 @Test fun personality(){assertTrue(VoiceCommands.reply("Amigável").contains("senhor Lucas"));assertEquals(.78f,VoiceCommands.pitch("Marquês"),.001f)}
}
