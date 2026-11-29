package com.egrz.bpmonitor;

import android.content.*;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent intent) {
        SharedPreferences p = c.getSharedPreferences("bp", 0);
        String kind = p.getString("kind", "high");
        p.edit().remove("at").putString("fired", kind).apply();
        if ("low".equals(kind)) Alerts.notify(c, "Low blood pressure", "87/55 mmHg, pulse 51");
        else Alerts.notify(c, "High blood pressure", "161/101 mmHg, pulse 98");
    }
}
