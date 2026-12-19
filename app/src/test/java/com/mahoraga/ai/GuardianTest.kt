package com.mahoraga.ai
import com.mahoraga.ai.domain.*
import org.junit.Test
import org.junit.Assert.*
class GuardianTest { @Test fun benign(){assertTrue(review(AppSignals(false,0,false)).isEmpty())}; @Test fun suspicious(){assertEquals(3,review(AppSignals(true,4,true)).size)} }