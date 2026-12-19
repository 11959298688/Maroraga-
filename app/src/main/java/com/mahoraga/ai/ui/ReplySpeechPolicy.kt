package com.mahoraga.ai.ui
import com.mahoraga.ai.nexus.RhPrivacyGate
object ReplySpeechPolicy {
 fun allowed(text:String, max:Int):Boolean = text.isNotBlank() && text.length <= max && !RhPrivacyGate.blocked(text)
 fun voiceAllowed(language:String,country:String,network:Boolean,missing:Boolean):Boolean = language=="pt" && country=="BR" && !network && !missing
}
