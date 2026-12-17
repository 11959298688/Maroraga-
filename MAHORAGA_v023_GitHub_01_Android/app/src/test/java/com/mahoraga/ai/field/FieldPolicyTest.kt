package com.mahoraga.ai.field
import org.junit.Test
import org.junit.Assert.*
class FieldPolicyTest {
 @Test fun low(){assertTrue(FieldPolicy.lowBattery(20,false));assertFalse(FieldPolicy.lowBattery(21,false))}
 @Test fun charging(){assertFalse(FieldPolicy.lowBattery(10,true))}
 @Test fun unknown(){assertFalse(FieldPolicy.lowBattery(null,false));assertFalse(FieldPolicy.lowBattery(-1,false))}
 @Test fun coordinates(){assertTrue(FieldPolicy.validCoordinates(-23.5,-46.6));assertFalse(FieldPolicy.validCoordinates(91.0,0.0));assertFalse(FieldPolicy.validCoordinates(Double.NaN,0.0))}
}
