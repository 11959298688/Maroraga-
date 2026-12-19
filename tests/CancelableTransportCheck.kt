package com.mahoraga.ai.nexus
import kotlinx.coroutines.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
fun main()=runBlocking {
 check(cancelableTransport({}, {42})==42)
 check(runCatching { cancelableTransport({}, { error("fixture") }) }.exceptionOrNull() is IllegalStateException)
 val started=CountDownLatch(1); val disconnected=CountDownLatch(1); val ended=CountDownLatch(1)
 val job=launch { cancelableTransport({disconnected.countDown()}) {started.countDown();try {Thread.sleep(30000)} finally {ended.countDown()}} }
 yield();check(started.await(2,TimeUnit.SECONDS));job.cancelAndJoin();check(disconnected.await(2,TimeUnit.SECONDS));check(ended.await(2,TimeUnit.SECONDS));check(job.isCancelled)
 println("6 verificações JVM aprovadas; transporte simulado, sem rede")
}
