package com.mahoraga.ai.nexus

import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.FutureTask
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Cancels the blocking transport as well as the waiting coroutine. */
internal suspend fun <T> cancelableTransport(disconnect: () -> Unit, work: () -> T): T =
 suspendCancellableCoroutine { continuation ->
  val task = FutureTask<Unit> {
   try { if (continuation.isActive) continuation.resume(work()) }
   catch (e: Exception) { if (continuation.isActive) continuation.resumeWithException(e) }
   finally { disconnect() }
  }
  continuation.invokeOnCancellation { task.cancel(true); disconnect() }
  if (continuation.isActive) Thread(task, "nexus-transport").apply { isDaemon = true; start() }
 }
