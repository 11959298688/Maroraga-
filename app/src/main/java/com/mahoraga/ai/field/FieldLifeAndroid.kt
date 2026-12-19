package com.mahoraga.ai.field
import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.CalendarContract
import android.app.*
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
 data class FieldAppointment(val id:Long,val title:String,val start:Long)
object FieldLifeAndroid {
 suspend fun agenda(c:Context):List<FieldAppointment> = withContext(Dispatchers.IO){
  if(c.checkSelfPermission(Manifest.permission.READ_CALENDAR)!=PackageManager.PERMISSION_GRANTED) return@withContext emptyList()
  val now=System.currentTimeMillis();val uri=CalendarContract.Instances.CONTENT_URI.buildUpon().also{ContentUris.appendId(it,now);ContentUris.appendId(it,now+86400000L)}.build()
  val out=mutableListOf<FieldAppointment>();c.contentResolver.query(uri,arrayOf("event_id","title","begin"),"begin >= ? AND allDay = 0",arrayOf(now.toString()),"begin ASC")?.use{while(it.moveToNext()&&out.size<50)out.add(FieldAppointment(it.getLong(0),it.getString(1)?:"Compromisso",it.getLong(2)))};out
 }
 fun route(c:Context,destination:String,waze:Boolean){val q=Uri.encode(destination);val intent=if(waze)Intent(Intent.ACTION_VIEW,Uri.parse("https://waze.com/ul?q=$q&navigate=yes")).setPackage("com.waze") else Intent(Intent.ACTION_VIEW,Uri.parse("geo:0,0?q=$q"));c.startActivity(intent)}
 fun notify(c:Context){if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return
 val n=c.getSystemService(NotificationManager::class.java);n.createNotificationChannel(NotificationChannel("field_agenda","Compromissos FIELD",NotificationManager.IMPORTANCE_DEFAULT));n.notify(501,Notification.Builder(c,"field_agenda").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("MAHORAGA").setContentText("Você tem um compromisso nos próximos 30 minutos.").setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true).build())}
}
