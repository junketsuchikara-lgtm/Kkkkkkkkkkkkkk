package com.Nexus.build

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*

/** Esqueleto de serviço em primeiro plano. Conecte a tarefa real antes de distribuir. */
class KeepAliveService:Service(){
 private var projection:MediaProjection?=null
 override fun onBind(intent:Intent?):IBinder?=null
 override fun onCreate(){super.onCreate();if(Build.VERSION.SDK_INT>=26){getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL,"Serviço do aplicativo",NotificationManager.IMPORTANCE_LOW))}}
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  @Suppress("DEPRECATION") val builder=if(Build.VERSION.SDK_INT>=26)Notification.Builder(this,CHANNEL)else Notification.Builder(this)
  val notification=builder.setContentTitle("Nexus-Build ").setContentText("Compartilhando a tela ao vivo").setSmallIcon(R.drawable.ic_stat_notify).setOngoing(true).setCategory(Notification.CATEGORY_SERVICE).build()
  if(Build.VERSION.SDK_INT>=29){val type=when{Build.VERSION.SDK_INT>=35->(ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);Build.VERSION.SDK_INT>=34->(ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);else->(ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)};startForeground(4107,notification,type)}else startForeground(4107,notification)
  @Suppress("DEPRECATION") val result=intent?.getIntExtra("projectionResult",Activity.RESULT_CANCELED)?:Activity.RESULT_CANCELED; @Suppress("DEPRECATION") val token:Intent?=intent?.getParcelableExtra("projectionData"); if(result==Activity.RESULT_OK&&token!=null){projection=(getSystemService(MediaProjectionManager::class.java)).getMediaProjection(result,token);projection?.registerCallback(object:MediaProjection.Callback(){override fun onStop(){stopSelf()}},Handler(Looper.getMainLooper()))}
  return START_NOT_STICKY
 }
 @Suppress("DEPRECATION") override fun onDestroy(){projection?.stop();projection=null;listener?.invoke();if(Build.VERSION.SDK_INT>=24)stopForeground(STOP_FOREGROUND_REMOVE)else stopForeground(true);super.onDestroy()}
 companion object{private const val CHANNEL="forge_service";@Volatile var listener:(()->Unit)?=null}
}