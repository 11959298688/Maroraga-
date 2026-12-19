package com.mahoraga.ai.nexus

/** Only explicitly selected, reviewed public messages; never truncate silently. */
object DialogueHistory {
 fun append(context:String, message:String, reviewed:Boolean):String? {
  if(!reviewed || message.isBlank() || RhPrivacyGate.blocked(message) || RhPrivacyGate.blocked(context)) return null
  val combined=listOf(context.trim(),message.trim()).filter{it.isNotEmpty()}.joinToString("\n---\n")
  return combined.takeIf{it.length<=2000 && !RhPrivacyGate.blocked(it)}
 }
}
