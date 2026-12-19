package com.mahoraga.ai.ui

import com.mahoraga.ai.nexus.RhPrivacyGate
import java.net.URLEncoder

/** Only user-entered, individually reviewed public queries. Never model output or history. */
object BrowserSearch {
 fun prepare(query:String, reviewed:Boolean):String? {
  val q=query.trim()
  if(!reviewed || q.isEmpty() || q.length>500 || RhPrivacyGate.blocked(q) || q.any{it.isISOControl()}) return null
  return "https://www.google.com/search?q="+URLEncoder.encode(q,"UTF-8")
 }
}
