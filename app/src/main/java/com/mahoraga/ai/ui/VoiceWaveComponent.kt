package com.mahoraga.ai.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.*
@Composable fun VoiceWaveComponent(active:Boolean,modifier:Modifier=Modifier){
 val phase=if(active)rememberInfiniteTransition(label="voice wave").animateFloat(0f,6.283185f,infiniteRepeatable(tween(1100,easing=LinearEasing)),label="phase") else rememberUpdatedState(0f)
 Canvas(modifier){repeat(19){i->val x=size.width*(i+.5f)/19;val h=size.height*(if(active) .12f+.75f*abs(sin(phase.value+i*.65f)) else .08f);drawLine(Color(0xFF00E5FF),Offset(x,center.y-h/2),Offset(x,center.y+h/2),strokeWidth=size.width/45,cap=StrokeCap.Round)}}
}
