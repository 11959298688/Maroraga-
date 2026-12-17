package com.mahoraga.ai.field
import android.content.Context
import android.hardware.*
import kotlin.math.abs
import kotlin.math.sqrt
class FieldMotionService(context:Context,private val report:(Motion)->Unit):SensorEventListener {
 private val manager=context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
 private var estimator=MotionEstimator(); private var active=false; private var last=0L; private var stepTime=0L
 fun start(useSteps:Boolean){stop();active=true;estimator=MotionEstimator();last=0;stepTime=0;report(Motion.UNKNOWN)
  manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let{manager.registerListener(this,it,200000)}
  if(useSteps)manager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)?.let{try{manager.registerListener(this,it,SensorManager.SENSOR_DELAY_NORMAL)}catch(_:SecurityException){}}
 }
 fun stop(){active=false;manager.unregisterListener(this);report(Motion.UNKNOWN)}
 override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int){}
 override fun onSensorChanged(event:SensorEvent){if(!active)return
  if(event.sensor.type==Sensor.TYPE_STEP_DETECTOR){stepTime=event.timestamp;estimator.step();report(estimator.state);return}
  if(event.timestamp-last<200000000L)return;last=event.timestamp
  if(stepTime>0 && event.timestamp-stepTime<4000000000L)return
  val v=event.values; if(v.size<3)return
  report(estimator.sample(abs(sqrt(v[0]*v[0]+v[1]*v[1]+v[2]*v[2])-SensorManager.GRAVITY_EARTH)))
 }
}
