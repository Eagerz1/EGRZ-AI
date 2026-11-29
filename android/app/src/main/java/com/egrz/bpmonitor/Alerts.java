package com.egrz.bpmonitor;

import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.os.*;

public class Alerts {
    static final String CHANNEL = "bp_urgent_v2";
    // urgent: six rapid hard pulses then a long buzz, four times (~10 s)
    static final long[] WARN = {0, 60, 40, 60, 40, 60, 40, 60, 40, 60, 40, 60, 40, 900, 150, 60, 40, 60, 40, 60, 40, 60, 40, 60, 40, 60, 40, 900, 150, 60, 40, 60, 40, 60, 40, 60, 40, 60, 40, 60, 40, 900, 150, 60, 40, 60, 40, 60, 40, 60, 40, 60, 40, 60, 40, 900};

    static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm.getNotificationChannel(CHANNEL) != null) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL, "Urgent blood pressure alerts", NotificationManager.IMPORTANCE_HIGH);
        ch.enableVibration(true);
        ch.setVibrationPattern(WARN);
        ch.setBypassDnd(true);
        nm.createNotificationChannel(ch);
    }

    static void notify(Context c, String title, String body) {
        ensureChannel(c);
        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
        b.setSmallIcon(android.R.drawable.stat_notify_error)
         .setContentTitle(title).setContentText(body)
         .setContentIntent(pi).setAutoCancel(true)
         .setCategory(Notification.CATEGORY_ALARM)
         .setPriority(Notification.PRIORITY_MAX)
         .setVibrate(WARN);
        Notification n = b.build();
        n.flags |= Notification.FLAG_INSISTENT; // keep repeating the vibration until opened or dismissed
        c.getSystemService(NotificationManager.class).notify(1, n);
        vibrate(c);
    }

    static void vibrate(Context c) {
        Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        if (v == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            int[] amp = new int[WARN.length];
            for (int i = 0; i < amp.length; i++) amp[i] = (i % 2 == 1) ? 255 : 0;
            v.vibrate(VibrationEffect.createWaveform(WARN, amp, -1));
        }
        else v.vibrate(WARN, -1);
    }

    static void stop(Context c) {
        Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null) v.cancel();
        c.getSystemService(NotificationManager.class).cancel(1);
    }

    static PendingIntent alarmIntent(Context c) {
        Intent i = new Intent(c, AlarmReceiver.class);
        return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void schedule(Context c, long atMillis, String kind) {
        c.getSharedPreferences("bp", 0).edit().putLong("at", atMillis).putString("kind", kind).apply();
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = alarmIntent(c);
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi);
        } else {
            PendingIntent show = PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(atMillis, show), pi);
        }
    }

    static void cancel(Context c) {
        c.getSystemService(AlarmManager.class).cancel(alarmIntent(c));
        c.getSharedPreferences("bp", 0).edit().remove("at").apply();
    }
}
