package com.mahoraga.ai.service
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
class MahoragaAccessibilityService : AccessibilityService() {
 companion object { @Volatile var active: MahoragaAccessibilityService? = null; private set }
 override fun onServiceConnected() { super.onServiceConnected(); active = this }
 override fun onAccessibilityEvent(event: AccessibilityEvent?) {} // no passive collection
 override fun onInterrupt() {}
 override fun onUnbind(intent: android.content.Intent?): Boolean { active = null; return super.onUnbind(intent) }
 override fun onDestroy() { active = null; super.onDestroy() }
 fun back() = performGlobalAction(GLOBAL_ACTION_BACK)
 fun home() = performGlobalAction(GLOBAL_ACTION_HOME)
 fun recent() = performGlobalAction(GLOBAL_ACTION_RECENTS)
 // Explicitly invoked, restricted to our own demo screen. No password or editable text.
 private fun demoRoot(): AccessibilityNodeInfo? = rootInActiveWindow?.takeIf { it.packageName?.toString() == packageName }
 fun inspectDemo(): List<String> {
  val root = demoRoot() ?: return emptyList()
  val out = mutableListOf<String>(); val queue = ArrayDeque<AccessibilityNodeInfo>(); queue.add(root)
  var count = 0
  while(queue.isNotEmpty() && count++ < 150) {
   val n = queue.removeFirst()
   if(n.isPassword || n.isEditable) continue
   out.add(listOfNotNull(n.className?.toString(), n.viewIdResourceName, n.text?.toString()?.take(100)).joinToString(" | "))
   for(i in 0 until minOf(n.childCount, 50)) n.getChild(i)?.let { queue.add(it) }
  }; return out
 }
 fun clickDemo(label: String): Boolean {
  if(label != "Botão de teste") return false
  val root = demoRoot() ?: return false
  val queue = ArrayDeque<AccessibilityNodeInfo>(); queue.add(root); var count = 0
  while(queue.isNotEmpty() && count++ < 150) {
   val n = queue.removeFirst(); if(n.isPassword || n.isEditable) continue
   if(n.text?.toString() == label && n.isVisibleToUser) {
    var target: AccessibilityNodeInfo? = n
    repeat(5) { val t = target ?: return false; if(t.isClickable && t.isEnabled) return t.performAction(AccessibilityNodeInfo.ACTION_CLICK); target = t.parent }
   }
   for(i in 0 until minOf(n.childCount,50)) n.getChild(i)?.let { queue.add(it) }
  }; return false
 }
 fun swipeDemo(x: Float,y: Float,endY: Float): Boolean {
  val root = demoRoot() ?: return false
  val bounds = android.graphics.Rect(); root.getBoundsInScreen(bounds)
  if(!bounds.contains(x.toInt(),y.toInt()) || !bounds.contains(x.toInt(),endY.toInt())) return false
  val path = Path().apply { moveTo(x,y); lineTo(x,endY) }
  return dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,350)).build(),null,null)
 }
}
