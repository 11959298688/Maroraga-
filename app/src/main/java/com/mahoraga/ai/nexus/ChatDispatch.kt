package com.mahoraga.ai.nexus

/** Distinguishes local mode from a rejected online request; never silently falls back. */
object ChatDispatch {
 enum class Mode { LOCAL, ONLINE, BLOCKED, NEED_CONSENT, INVALID }
 fun decide(text:String, context:String, reviewed:Boolean, cost:Boolean):Mode {
  if(RhPrivacyGate.blocked(text) || RhPrivacyGate.blocked(context)) return Mode.BLOCKED
  if(text.isBlank() || text.length>4000 || context.length>2000) return Mode.INVALID
  if(!reviewed && !cost) return Mode.LOCAL
  if(!reviewed || !cost) return Mode.NEED_CONSENT
  return Mode.ONLINE
 }
}
