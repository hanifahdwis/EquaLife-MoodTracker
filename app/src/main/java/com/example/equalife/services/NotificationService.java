package com.example.equalife.services;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.example.equalife.NotificationReceiver;

import java.util.Calendar;

public class NotificationService {

    private static final String TAG = "NotificationService";
    public static final String CHANNEL_HYDRATION_ID = "hydration_channel";
    public static final String CHANNEL_SLEEP_ID = "sleep_channel";

    private Context mContext;
    private AlarmManager mAlarmManager;

    public NotificationService(Context context) {
        this.mContext = context;
        this.mAlarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    public void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel hydrationChannel = new NotificationChannel(
                    CHANNEL_HYDRATION_ID,
                    "Pengingat Hidrasi",
                    NotificationManager.IMPORTANCE_HIGH);
            hydrationChannel.setDescription("Pengingat berkala untuk minum air");

            NotificationChannel sleepChannel = new NotificationChannel(
                    CHANNEL_SLEEP_ID,
                    "Pengingat Tidur",
                    NotificationManager.IMPORTANCE_HIGH);
            sleepChannel.setDescription("Pengingat untuk jadwal tidur ideal Anda");

            NotificationManager manager = mContext.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(hydrationChannel);
            manager.createNotificationChannel(sleepChannel);
            Log.d(TAG, "Notification channels created.");
        }
    }

    public void scheduleHydrationReminders(int intervalInMinutes) {
        Intent intent = new Intent(mContext, NotificationReceiver.class);
        intent.setAction("HYDRATION_REMINDER");
        intent.putExtra("title", "💧 Waktunya Minum!");
        intent.putExtra("text", "Jangan lupa penuhi kebutuhan cairan tubuh Anda.");
        intent.putExtra("channel_id", CHANNEL_HYDRATION_ID);
        intent.putExtra("notification_id", 101);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                mContext, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long intervalMillis = (long) intervalInMinutes * 60 * 1000;
        long triggerAtMillis = System.currentTimeMillis() + intervalMillis;

        mAlarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                intervalMillis,
                pendingIntent
        );
        Log.d(TAG, "Alarm Hidrasi disetel. Berulang setiap " + intervalInMinutes + " menit.");
    }

    public void scheduleSleepReminder(String sleepTimeString) {
        try {
            String[] parts = sleepTimeString.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);

            if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }

            Intent intent = new Intent(mContext, NotificationReceiver.class);
            intent.setAction("SLEEP_REMINDER");
            intent.putExtra("title", "🌙 Waktunya Tidur!");
            intent.putExtra("text", "Saatnya istirahat untuk aktivitas esok hari.");
            intent.putExtra("channel_id", CHANNEL_SLEEP_ID);
            intent.putExtra("notification_id", 102);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    mContext, 2, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            mAlarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
            );
            Log.d(TAG, "Alarm Tidur disetel. Harian jam " + sleepTimeString);

        } catch (Exception e) {
            Log.e(TAG, "Gagal menyetel alarm tidur", e);
        }
    }
}