package com.mauridev.sanna;

import android.app.*;
import android.content.*;
import android.os.*;

public class HandsFreeService extends Service {
    private static final int ID=42;
    @Override public void onCreate(){
        super.onCreate();
        String ch="mauriasist_voice";
        if(Build.VERSION.SDK_INT>=26)((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(new NotificationChannel(ch,"Control de voz",NotificationManager.IMPORTANCE_LOW));
        Notification n=new Notification.Builder(this,ch).setContentTitle("MauriAsist está activo").setContentText("Servicio manual en primer plano; no hay wake word continuo.").setSmallIcon(android.R.drawable.ic_btn_speak_now).setOngoing(true).build();
        startForeground(ID,n);
    }
    @Override public int onStartCommand(Intent i,int f,int id){return START_NOT_STICKY;}
    @Override public android.os.IBinder onBind(Intent i){return null;}
}
