package dev.waitless;

import android.app.Notification;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.service.notification.*;

public class Watch extends NotificationListenerService {
    static volatile boolean connected;
    @Override public void onListenerConnected() {
        connected = true;
        Deadline.prefs(this).edit().putLong("connection",System.currentTimeMillis()).apply();
    }
    @Override public void onListenerDisconnected() {
        connected = false;
        if (Deadline.prefs(this).contains("end"))
            Deadline.update(this,"Monitoring interrupted. Check the source manually.",false);
    }

    @Override public void onNotificationPosted(StatusBarNotification item) {
        SharedPreferences p = Deadline.prefs(this);
        long end = p.getLong("end",0);
        if (end==0 || item.getPostTime()<p.getLong("start",0) ||
            !item.getPackageName().equals(p.getString("app",""))) return;
        Bundle extras = item.getNotification().extras;
        if (extras==null) return;
        CharSequence preview = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (preview == null) preview = extras.getCharSequence(Notification.EXTRA_TEXT,"");
        String body = preview.toString();
        String title = extras.getCharSequence(Notification.EXTRA_TITLE,"").toString();
        Signal.Result result = Signal.check(System.currentTimeMillis(),end,p.getString("app",""),
            p.getString("sender",""),p.getString("phrase",""),item.getPackageName(),title,body);
        if (result==Signal.Result.EXPIRED) Deadline.expire(this);
        if (result==Signal.Result.CANDIDATE && !p.getBoolean("candidate",false)) {
            p.edit().putBoolean("candidate",true).apply();
            Deadline.update(this,"Possible match. Open the source and confirm or keep waiting.",false);
        }
    }
}
