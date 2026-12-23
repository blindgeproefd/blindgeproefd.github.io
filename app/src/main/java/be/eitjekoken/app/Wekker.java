package be.eitjekoken.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;

/** Gaat af als het eitje klaar is, ook wanneer het scherm uit staat. */
public class Wekker extends BroadcastReceiver {
    static final String KANAAL = "eitje_klaar";
    static final long MAX_MS = 120_000;

    private static PendingIntent open(Context c) {
        return PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent af(Context c) {
        return PendingIntent.getBroadcast(c, 1, new Intent(c, Wekker.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static void maakKanaal(Context c) {
        NotificationChannel k = new NotificationChannel(KANAAL, "Eitje klaar", NotificationManager.IMPORTANCE_HIGH);
        k.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
        k.enableVibration(true);
        k.setVibrationPattern(new long[]{0, 400, 200, 400, 600});
        k.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        c.getSystemService(NotificationManager.class).createNotificationChannel(k);
    }

    static void zet(Context c, long eind) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(eind, open(c)), af(c));
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, eind, af(c));
        }
    }

    static void wis(Context c) {
        c.getSystemService(AlarmManager.class).cancel(af(c));
        c.getSystemService(NotificationManager.class).cancel(1);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        if (MainActivity.zichtbaar) return; // de app rinkelt dan zelf
        maakKanaal(c);
        Notification n = new Notification.Builder(c, KANAAL)
                .setSmallIcon(R.drawable.melding)
                .setColor(0xFFC4321C)
                .setContentTitle("Je eitje is klaar!")
                .setContentText("Haal het meteen uit het water.")
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentIntent(open(c))
                .setAutoCancel(true)
                .setTimeoutAfter(MAX_MS)
                .build();
        n.flags |= Notification.FLAG_INSISTENT; // blijft rinkelen tot ze reageert
        c.getSystemService(NotificationManager.class).notify(1, n);
    }
}
