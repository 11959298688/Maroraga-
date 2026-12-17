package com.mahoraga.ai.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import kotlin.math.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class WheelState(val label:String) { IDLE("Disponível"), LISTEN("Ouvindo"), THINK("Processando"), AI("Consultando IAs"), ERROR("Erro"), ADAPT("Adaptado") }
object WheelBus {
 private val mutable = MutableStateFlow(WheelState.IDLE)
 val state = mutable.asStateFlow()
 fun update(value:WheelState) { mutable.value=value }
}
@Composable fun Wheel(state:WheelState, modifier:Modifier=Modifier.size(200.dp)) {
 MahoragaWheel(state,modifier,animated=state!=WheelState.IDLE)
}
