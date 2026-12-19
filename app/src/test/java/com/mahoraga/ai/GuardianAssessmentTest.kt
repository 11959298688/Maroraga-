package com.mahoraga.ai
import com.mahoraga.ai.domain.*
import org.junit.Test
import org.junit.Assert.*
class GuardianAssessmentTest {
 @Test fun benign(){assertTrue(GuardianAssessment.avaliar(SinaisApp("fixture",Origem.LOJA_CONHECIDA,emptySet())).isEmpty())}
 @Test fun unknown(){assertEquals("ORIGEM",GuardianAssessment.avaliar(SinaisApp("fixture",Origem.DESCONHECIDA,emptySet())).single().codigo)}
 @Test fun permission(){assertEquals("PERMISSOES",GuardianAssessment.avaliar(SinaisApp("fixture",Origem.LOJA_CONHECIDA,setOf("android.permission.CAMERA"))).single().codigo)}
 @Test fun battery(){assertEquals(8.0,GuardianAssessment.quedaPorHora(90,88,15,false)!!,0.001)}
 @Test fun charging(){assertNull(GuardianAssessment.quedaPorHora(90,88,15,true))}
 @Test fun shortInterval(){assertNull(GuardianAssessment.quedaPorHora(90,88,1,false))}
}
