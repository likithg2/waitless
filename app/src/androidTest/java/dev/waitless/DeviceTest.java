package dev.waitless;

import android.app.*;
import android.content.*;
import android.os.*;

public class DeviceTest extends Instrumentation {
    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        start();
    }
    @Override public void onStart() {
        Bundle result = new Bundle();
        Context c = getTargetContext();
        try {
            Intent open = new Intent(c,Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Activity screen = startActivitySync(open);
            waitForIdleSync();
            SharedPreferences p = Deadline.prefs(c);
            try (ParcelFileDescriptor pipe=getUiAutomation().executeShellCommand(
                    "cmd notification allow_listener dev.waitless/dev.waitless.Watch");
                 java.io.InputStream input=new ParcelFileDescriptor.AutoCloseInputStream(pipe)) {
                byte[] buffer = new byte[1024];
                while(input.read(buffer)>0) { /* drain command output */ }
            }
            Watch.requestRebind(new ComponentName(c,Watch.class));
            for(int i=0;i<200&&!Watch.connected;i++) SystemClock.sleep(100);
            if (!Watch.connected) throw new AssertionError("No listener");
            p.edit().clear().putString("app",c.getPackageName()).putString("phrase","order|ready|!not")
                .putString("fallback","Check desk").putLong("end",System.currentTimeMillis()+60000).commit();
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel("test","Test",3));
            Notification.Builder b = new Notification.Builder(c,"test")
                .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Desk");
            nm.notify(20,b.setContentText("Order not ready").build());
            SystemClock.sleep(1500);
            if(p.contains("candidate")) throw new AssertionError("False match");
            nm.notify(21,b.setContentText("Your order is ready").build());
            for(int i=0;i<80&&!p.contains("candidate");i++) SystemClock.sleep(100);
            if(!p.contains("candidate")) throw new AssertionError("Expected match");
            p.edit().putLong("end",1).commit();
            runOnMainSync(()->Deadline.expire(c));
            if(p.contains("end") || !p.getString("status","").contains("Check desk"))
                throw new AssertionError("Missing fallback");
            runOnMainSync(screen::finish);
            result.putString("stream","DEVICE_PASS");
            finish(Activity.RESULT_OK,result);
        } catch(Throwable failure) {
            result.putString("stream",failure.toString());
            finish(Activity.RESULT_CANCELED,result);
        }
    }
}
