package com.mauridev.sanna;

import android.app.Notification;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.os.Bundle;

public class MauriNotificationListener extends NotificationListenerService {
    private static final String WA="com.whatsapp", TG="org.telegram.messenger";
    @Override public void onNotificationPosted(StatusBarNotification sbn){
        String pkg=sbn.getPackageName();
        if(!WA.equals(pkg)&&!TG.equals(pkg))return;
        Bundle e=sbn.getNotification().extras;
        CharSequence title=e.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence text=e.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if(text==null)text=e.getCharSequence(Notification.EXTRA_TEXT);
        if(text==null)return;
        String preview=(title==null?"":title+": ")+text;
        int threshold=getSharedPreferences("settings",MODE_PRIVATE).getInt("threshold",180);
        String spoken=MessageClassifier.localFallback(preview,threshold);
        SpeechQueue.get(this).speak(spoken);
        getSharedPreferences("history",MODE_PRIVATE).edit().putString(String.valueOf(System.currentTimeMillis()),spoken).apply();
    }
}
