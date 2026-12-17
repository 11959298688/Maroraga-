package com.mahoraga.ai.field
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.BatteryManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.location.LocationListener

// Serviço de leitura em primeiro plano; não é um Android Service de background.
class FieldService(private val context:Context) {
 data class Battery(val percent:Int?,val charging:Boolean)
 fun battery():Battery {
  val i=context.registerReceiver(null,IntentFilter(Intent.ACTION_BATTERY_CHANGED))
  val level=i?.getIntExtra(BatteryManager.EXTRA_LEVEL,-1)?:-1
  val scale=i?.getIntExtra(BatteryManager.EXTRA_SCALE,-1)?:-1
  val status=i?.getIntExtra(BatteryManager.EXTRA_STATUS,-1)
  return Battery(if(level>=0 && scale>0) (100L*level/scale).toInt().coerceIn(0,100) else null,status==BatteryManager.BATTERY_STATUS_CHARGING || status==BatteryManager.BATTERY_STATUS_FULL)
 }
 private val manager=context.getSystemService(LocationManager::class.java)
 private val handler=Handler(Looper.getMainLooper())
 private var signal:CancellationSignal?=null
 private var listener:LocationListener?=null
 private var timeout:Runnable?=null
 private var generation=0
 fun cancel(){ generation++; signal?.cancel(); signal=null; listener?.let{manager.removeUpdates(it)}; listener=null; timeout?.let{handler.removeCallbacks(it)}; timeout=null }
 @Suppress("MissingPermission")
 fun locate(result:(Location?,String)->Unit){
  cancel(); val token=generation
  val fine=context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
  val coarse=context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
  if(!fine && !coarse){result(null,"Permissão necessária");return}
  fun finish(location:Location?,message:String){if(token!=generation)return;cancel();result(location,message)}
  try {
   val provider=when {fine && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)->LocationManager.GPS_PROVIDER;manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)->LocationManager.NETWORK_PROVIDER;else->null}
   if(provider==null){finish(null,"Localização indisponível ou desligada");return}
   timeout=Runnable{finish(null,"Tempo esgotado. Tente novamente em local aberto.")}.also{handler.postDelayed(it,20000)}
   if(Build.VERSION.SDK_INT>=30){val s=CancellationSignal();signal=s;manager.getCurrentLocation(provider,s,context.mainExecutor){finish(it,if(it==null) "Sem posição" else "Posição recebida")}}
   else {val l=object:LocationListener{override fun onLocationChanged(location:Location){finish(location,"Posição recebida")};override fun onProviderEnabled(provider:String){};override fun onProviderDisabled(provider:String){finish(null,"Localização desligada")};override fun onStatusChanged(provider:String?,status:Int,extras:android.os.Bundle?){} };listener=l;manager.requestSingleUpdate(provider,l,Looper.getMainLooper())}
  }catch(e:Exception){finish(null,"Não foi possível consultar a localização")}
 }
}
