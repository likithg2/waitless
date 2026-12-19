package dev.waitless;

import android.app.*;
import android.content.*;
import java.util.Date;

public class Deadline extends BroadcastReceiver {
    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("watch",Context.MODE_PRIVATE);
    }

    static void schedule(Context c, long when) {
        PendingIntent pi = PendingIntent.getBroadcast(c,0,new Intent(c,Deadline.class),
            PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarms = c.getSystemService(AlarmManager.class);
        if (when == 0) alarms.cancel(pi);
        else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);
    }

    static void update(Context c,String status,boolean finish) {
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor edit = p.edit();
        if (finish) {
            schedule(c,0);
            edit.clear();
        }
        edit.putString("status",status).apply();
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("updates","Wait updates",
            NotificationManager.IMPORTANCE_HIGH));
        if (!nm.areNotificationsEnabled()) return;
        PendingIntent open = PendingIntent.getActivity(c,0,new Intent(c,Main.class),
            PendingIntent.FLAG_IMMUTABLE);
        nm.notify(1,new Notification.Builder(c,"updates")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Waitless")
            .setContentText(status).setStyle(new Notification.BigTextStyle().bigText(status))
            .setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(open)
            .setAutoCancel(true).build());
    }

    static void expire(Context c) {
        SharedPreferences p = prefs(c);
        long end = p.getLong("end",0);
        if (end>0 && end<=System.currentTimeMillis()) {
            String info = p.getBoolean("candidate",false) ? "Review the possible match. "
                : "No match observed. Check the source. ";
            update(c,info+p.getString("fallback",""),true);
        }
    }

    @Override public void onReceive(Context c, Intent intent) {
        expire(c);
        long end = prefs(c).getLong("end",0);
        if (end>0) {
            schedule(c,end);
            if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()))
                update(c,"Device restarted. Check for missed messages.",false);
        }
    }
}
