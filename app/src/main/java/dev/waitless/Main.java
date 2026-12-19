package dev.waitless;

import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.widget.*;
import android.view.View;
import java.util.Date;

public class Main extends Activity {
    LinearLayout box;
    TextView status;
    SharedPreferences p;
    final SharedPreferences.OnSharedPreferenceChangeListener observer = (prefs,key) -> refresh();

    TextView label(String s,int size) {
        TextView v = new TextView(this);
        v.setText(s);
        v.setTextSize(size);
        v.setTextColor(0xff113d38);
        v.setPadding(0,18,0,14);
        box.addView(v);
        return v;
    }
    EditText field(String hint,String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setSingleLine();
        box.addView(e);
        return e;
    }
    void button(String text, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(action);
        box.addView(b);
    }
    void refresh() {
        long end = p.getLong("end",0);
        String msg = p.getString("status","Ready for your first wait");
        if (end>0) msg += "\n"+p.getString("app","")+" until "+new Date(end);
        status.setText(msg+"\nListener "+(Watch.connected?"connected":"offline"));
    }
    @Override protected void onResume() {
        super.onResume();
        p.registerOnSharedPreferenceChangeListener(observer);
        ComponentName listener = new ComponentName(this,Watch.class);
        if (!Watch.connected && getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(listener)) {
            Watch.requestRebind(listener);
        }
        Deadline.expire(this);
        refresh();
    }
    @Override protected void onPause() {
        p.unregisterOnSharedPreferenceChangeListener(observer);
        super.onPause();
    }
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        p = Deadline.prefs(this);
        ScrollView scroll = new ScrollView(this);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(46,108,46,140);
        box.setBackgroundColor(0xffeff5ef);
        scroll.addView(box);
        setContentView(scroll);
        label("Waitless",36);
        status = label("",18);
        button("Finish or clear",v -> {
            Deadline.schedule(this,0);
            p.edit().clear().apply();
            getSystemService(NotificationManager.class).cancel(1);
            refresh();
        });
        button("Dismiss candidate and keep waiting",v -> {
            if (p.contains("end")) p.edit().remove("candidate").putString("status","Waiting").apply();
        });
        label("Android grants broad notification access. Only the selected app is matched locally. Hidden or delayed alerts may be missed. Deadlines are approximate.",15);
        button("Manage notification access",v ->
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        label("New wait",24);
        EditText app = field("Android package",p.getString("app","com.whatsapp"));
        EditText sender = field("Exact notification title (optional)",p.getString("sender",""));
        label("Use | between required phrases. Prefix exclusions with ! e.g. order | ready | !not. Empty matches Meet links.",15);
        EditText phrase = field("Phrase (blank for Google Meet link)",p.getString("phrase",""));
        EditText sample = field("Optional sample message to test","");
        sample.setSaveEnabled(false);
        button("Test message locally",v -> {
            Signal.Result r = Signal.check(0,1,"test","",phrase.getText().toString().trim(),
                "test","",sample.getText().toString());
            Toast.makeText(this,r==Signal.Result.CANDIDATE?"Candidate found":"No match",Toast.LENGTH_LONG).show();
        });
        label("Minutes until fallback",15);
        EditText minutes = field("1 to 1440","30");
        minutes.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText fallback = field("Fallback action","Contact the organizer");
        button("Start waiting",v -> {
            if (p.contains("end")) { status.setText("Finish the current wait first."); return; }
            if (Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);
                return;
            }
            if (!Watch.connected || !getSystemService(NotificationManager.class).areNotificationsEnabled()) {
                status.setText("Enable notification access and alerts first."); return;
            }
            String rule = phrase.getText().toString().trim();
            if (!rule.isEmpty() && !Signal.matches(rule,rule.replaceAll("![^|]*",""))) {
                phrase.setError("Add a required phrase and check separators and exclusions.");
                return;
            }
            int m;
            try { m = Integer.parseInt(minutes.getText().toString()); }
            catch (NumberFormatException invalid) { m = 0; }
            String pkg = app.getText().toString().trim();
            if (m<1 || m>1440 || pkg.isEmpty() || pkg.equals(getPackageName())) {
                status.setText("Enter another app package and 1–1440 minutes."); return;
            }
            long now = System.currentTimeMillis(), end = now+m*60000L;
            p.edit().clear().putLong("start",now).putLong("end",end)
                .putString("app",pkg).putString("sender",sender.getText().toString().trim())
                .putString("phrase",phrase.getText().toString().trim())
                .putString("fallback",fallback.getText().toString()).putString("status","Waiting").apply();
            Deadline.schedule(this,end);
            scroll.smoothScrollTo(0,0);
        });
    }
}
