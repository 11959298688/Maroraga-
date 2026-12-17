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

import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.delay

@Composable fun MahoragaWheel(state:WheelState, modifier:Modifier=Modifier.size(200.dp), animated:Boolean=true, onAdapted:()->Unit={}) {
 val lifecycle=LocalLifecycleOwner.current.lifecycle
 val lifecycleState by lifecycle.currentStateFlow.collectAsStateWithLifecycle()
 val active=animated && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
 var finished by remember(state){mutableStateOf(false)}
 val callback by rememberUpdatedState(onAdapted)
 LaunchedEffect(state,active){if(state==WheelState.ADAPT && active && !finished){delay(1000);finished=true;callback()}}
 val visual=if(finished && state==WheelState.ADAPT) WheelState.IDLE else state
 val (angle,alpha,pulse)=if(active && visual!=WheelState.ADAPT){
  key(visual){
   val loop=rememberInfiniteTransition(label="wheel")
   val angle=if(visual==WheelState.THINK || visual==WheelState.AI) loop.animateFloat(0f,360f,infiniteRepeatable(tween(20000,easing=LinearEasing)),label="rotation") else rememberUpdatedState(0f)
   val alpha=loop.animateFloat(if(visual==WheelState.IDLE) .9f else .55f,1f,infiniteRepeatable(tween(if(visual==WheelState.ERROR) 250 else 1200),RepeatMode.Reverse),label="glow")
   val pulse=if(visual==WheelState.LISTEN) loop.animateFloat(.96f,1.03f,infiniteRepeatable(tween(650),RepeatMode.Reverse),label="pulse") else rememberUpdatedState(1f)
   Triple(angle,alpha,pulse)
  }
 }else{
  var spin by remember(active,visual){mutableStateOf(false)}
  LaunchedEffect(active,visual){spin=active && visual==WheelState.ADAPT}
  val angle=animateFloatAsState(if(spin)360f else 0f,tween(if(spin)1000 else 0,easing=FastOutSlowInEasing),label="adaptation")
  val alpha=animateFloatAsState(if(spin)1f else .9f,tween(150),label="flash")
  val pulse=animateFloatAsState(if(spin)1.04f else 1f,tween(200),label="flash scale")
  Triple(angle,alpha,pulse)
 }
 Canvas(modifier.semantics { contentDescription="Roda do Mahoraga: ${visual.label}" }) {
  val c=center; val r=size.minDimension*.32f; val a=alpha.value
  val color=when(visual){WheelState.AI->Color(0xFF00E5FF);WheelState.ERROR->Color(0xFFDC143C);else->Color(0xFFD4AF37)}
  val brush=if(visual==WheelState.AI||visual==WheelState.ERROR) SolidColor(color) else Brush.linearGradient(listOf(Color(0xFF88602A),Color(0xFFFFD700),Color(0xFFB58A43),Color(0xFFF4D58B)),Offset.Zero,Offset(size.width,size.height))
  val energy=if(visual==WheelState.ERROR) color else if(visual==WheelState.AI) color else Color(0xFF00E5FF)
  drawCircle(Brush.radialGradient(listOf(energy.copy(alpha=.13f),Color.Transparent),c,r*1.5f),r*1.5f,c)
  repeat(96){i-> val t=i*PI/48; val d=Offset(cos(t).toFloat(),sin(t).toFloat()); drawLine(energy.copy(alpha=if(i%4==0).55f else .18f),c+d*r*1.38f,c+d*r*(if(i%4==0)1.46f else 1.42f),r*.009f) }
  drawCircle(energy.copy(alpha=.35f),r*1.28f,c,style=Stroke(r*.012f))
  drawCircle(energy.copy(alpha=.55f),r*.82f,c,style=Stroke(r*.018f))
  rotate(-angle.value,c) {
   if(visual==WheelState.AI || visual==WheelState.THINK) repeat(4){ i -> drawArc(energy.copy(alpha=.35f),i*90f,35f,false,topLeft=c-Offset(r*1.34f,r*1.34f),size=androidx.compose.ui.geometry.Size(r*2.68f,r*2.68f),style=Stroke(r*.025f)) }
  }
  scale(pulse.value,pulse.value,c) {
  rotate(angle.value,c) {
   drawCircle(color.copy(alpha=.15f*a),r*1.05f,c,style=Stroke(r*.18f))
   drawCircle(Color(0xFF48351E),r,c,style=Stroke(r*.15f))
   drawCircle(brush,r,c,alpha=a,style=Stroke(r*.105f))
   drawCircle(brush,r*.91f,c,alpha=a,style=Stroke(r*.018f))
   drawCircle(brush,r*1.08f,c,alpha=a,style=Stroke(r*.022f))
   repeat(8){i-> rotate(i*45f,c){
    val spoke=Path().apply {moveTo(c.x-r*.055f,c.y-r*.18f);lineTo(c.x-r*.095f,c.y-r*.87f);lineTo(c.x,c.y-r*.97f);lineTo(c.x+r*.095f,c.y-r*.87f);lineTo(c.x+r*.055f,c.y-r*.18f);close()}
    drawPath(spoke,brush,alpha=a)
    val tip=Path().apply{moveTo(c.x-r*.12f,c.y-r*1.06f);lineTo(c.x,c.y-r*1.48f);lineTo(c.x+r*.12f,c.y-r*1.06f);close()}
    drawPath(tip,brush,alpha=a)
    drawLine(energy.copy(alpha=.7f*a),Offset(c.x,c.y-r*1.12f),Offset(c.x,c.y-r*1.36f),r*.018f)
    drawCircle(brush,r*.078f,Offset(c.x,c.y-r*.64f),alpha=a)
    drawCircle(energy,r*.043f,Offset(c.x,c.y-r*.64f),alpha=a)
    drawCircle(energy,r*.035f,Offset(c.x,c.y-r),alpha=a)
   }}
   drawCircle(brush,r*.25f,c,alpha=a);drawCircle(Color(0xFF15232C),r*.19f,c)
   drawCircle(energy,r*.16f,c,alpha=a,style=Stroke(r*.025f));drawCircle(brush,r*.105f,c,alpha=a)
  }
 }
 }
}
