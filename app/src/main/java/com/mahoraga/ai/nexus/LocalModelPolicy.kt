package com.mahoraga.ai.nexus

/** Planning only: no download, network access or inference. */
object LocalModelPolicy {
 enum class State { NOT_INSTALLED, UNVERIFIED, INSUFFICIENT_MEMORY, READY_TO_TEST, VERIFIED }
 fun assess(installed:Boolean, hashVerified:Boolean, availableMiB:Long, requiredMiB:Long, inferencePassed:Boolean):State {
  if(!installed) return State.NOT_INSTALLED
  if(!hashVerified || requiredMiB<=0 || availableMiB<0) return State.UNVERIFIED
  if(availableMiB<requiredMiB) return State.INSUFFICIENT_MEMORY
  return if(inferencePassed) State.VERIFIED else State.READY_TO_TEST
 }
 fun mayUse(state:State, text:String, context:String, approved:Boolean):Boolean =
  state==State.VERIFIED && approved && text.isNotBlank() && text.length<=4000 && context.length<=2000 && !RhPrivacyGate.blocked(text) && !RhPrivacyGate.blocked(context)
}
