package com.mahoraga.ai.service
import android.app.*
import android.content.*
import android.graphics.*
import android.os.*
import android.provider.Settings
import android.view.*
import com.mahoraga.ai.MainActivity
import com.mahoraga.ai.ui.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import kotlin.math.*

class OverlayService:Service(){
 private var view:OverlayWheelView?=null
 private lateinit var wm:WindowManager
 private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
 override fun onBind(intent:Intent?):IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
  if(intent?.action=="stop" || !Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY}
  if(view!=null)return START_NOT_STICKY
  val nm=getSystemService(NotificationManager::class.java)
  nm.createNotificationChannel(NotificationChannel("overlay","Roda flutuante",NotificationManager.IMPORTANCE_LOW))
  val stop=PendingIntent.getService(this,1,Intent(this,OverlayService::class.java).setAction("stop"),PendingIntent.FLAG_IMMUTABLE)
  val open=PendingIntent.getActivity(this,2,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)
  try {
   startForeground(41,Notification.Builder(this,"overlay").setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("Mahoraga: roda ativa").setContentText("Toque para abrir ou pare a roda").setContentIntent(open).setOngoing(true).addAction(Notification.Action.Builder(null,"Parar",stop).build()).build())
   wm=getSystemService(WindowManager::class.java)
   val side=(80*resources.displayMetrics.density).toInt()
   val lp=WindowManager.LayoutParams(side,side,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.LEFT;x=20;y=160}
   val v=OverlayWheelView(this);val slop=ViewConfiguration.get(this).scaledTouchSlop
   var sx=0f;var sy=0f;var ox=0;var oy=0;var dragging=false
   fun clamp(){val bounds=if(Build.VERSION.SDK_INT>=30)wm.currentWindowMetrics.bounds else Rect(0,0,resources.displayMetrics.widthPixels,resources.displayMetrics.heightPixels);lp.x=lp.x.coerceIn(0,(bounds.width()-side).coerceAtLeast(0));lp.y=lp.y.coerceIn(0,(bounds.height()-side).coerceAtLeast(0))}
   v.setOnTouchListener{_,e->when(e.actionMasked){
    MotionEvent.ACTION_DOWN->{sx=e.rawX;sy=e.rawY;ox=lp.x;oy=lp.y;dragging=false;true}
    MotionEvent.ACTION_MOVE->{val dx=e.rawX-sx;val dy=e.rawY-sy;if(hypot(dx,dy)>slop)dragging=true;if(dragging){lp.x=ox+dx.toInt();lp.y=oy+dy.toInt();clamp();runCatching{wm.updateViewLayout(v,lp)}.onFailure{stopSelf()}};true}
    MotionEvent.ACTION_UP->{if(!dragging)v.performClick();true}
    MotionEvent.ACTION_CANCEL->true
    else->false}}
   v.setOnClickListener{runCatching{startActivity(Intent(this,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))}.onFailure{android.widget.Toast.makeText(this,"Abra pela notificação",android.widget.Toast.LENGTH_SHORT).show()}}
   clamp();wm.addView(v,lp);view=v
   scope.launch{WheelBus.state.collect{v.setWheelState(it)}}
  }catch(e:Exception){stopSelf()}
  return START_NOT_STICKY
 }
 override fun onDestroy(){scope.cancel();view?.let{runCatching{wm.removeView(it)}};view=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy()}
}

private class OverlayWheelView(context:Context):View(context){
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 private var state=WheelState.IDLE;private var since=0L
 init{isClickable=true;isFocusable=true;contentDescription="Abrir Mahoraga"}
 fun setWheelState(s:WheelState){state=s;since=SystemClock.uptimeMillis();contentDescription="Abrir Mahoraga: ${s.label}";invalidate()}
 override fun performClick():Boolean {super.performClick();return true}
 override fun onDraw(canvas:Canvas){super.onDraw(canvas);val c=width/2f;val y=height/2f;val r=min(c,y)*.65f;val elapsed=SystemClock.uptimeMillis()-since
  val angle=when(state){WheelState.THINK,WheelState.AI->(elapsed%9000)/25f;WheelState.ADAPT->(elapsed/850f).coerceIn(0f,1f)*360f;else->0f}
  paint.shader=null;paint.alpha=255;paint.style=Paint.Style.FILL;paint.color=0xDD101722.toInt();canvas.drawCircle(c,y,min(c,y)*.98f,paint)
  canvas.save();canvas.rotate(angle,c,y)
  paint.color=when(state){WheelState.AI->0xFF57BAFF.toInt();WheelState.ERROR->0xFFEF6262.toInt();else->0xFFD6B46B.toInt()}
  if(state!=WheelState.AI&&state!=WheelState.ERROR)paint.shader=LinearGradient(0f,0f,width.toFloat(),height.toFloat(),intArrayOf(0xFF88602A.toInt(),0xFFFFE5A0.toInt(),0xFFB58A43.toInt()),null,Shader.TileMode.CLAMP)
  paint.alpha=if(state==WheelState.LISTEN)(190+65*cos(elapsed*PI/700)).toInt() else 255
  paint.style=Paint.Style.STROKE;paint.strokeWidth=r*.085f;canvas.drawCircle(c,y,r,paint);paint.strokeWidth=r*.035f;canvas.drawCircle(c,y,r*.73f,paint)
  paint.strokeWidth=r*.065f;paint.strokeCap=Paint.Cap.ROUND
  repeat(8){i->val t=i*PI/4;val dx=cos(t).toFloat();val dy=sin(t).toFloat();canvas.drawLine(c+dx*r*.25f,y+dy*r*.25f,c+dx*r*1.34f,y+dy*r*1.34f,paint);paint.style=Paint.Style.FILL;canvas.drawCircle(c+dx*r*1.34f,y+dy*r*1.34f,r*.12f,paint);paint.style=Paint.Style.STROKE}
  paint.style=Paint.Style.FILL;canvas.drawCircle(c,y,r*.2f,paint);canvas.restore();paint.shader=null
  if(isShown&&(state==WheelState.LISTEN||state==WheelState.THINK||state==WheelState.AI||(state==WheelState.ADAPT&&elapsed<850)))postInvalidateDelayed(33)
 }
}
