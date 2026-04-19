package com.example.quanlythuchi.util;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.quanlythuchi.R;
import com.example.quanlythuchi.activity.SplashActivity;

import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "qltc_daily_reminder";
    public static final int NOTIF_ID = 1001;
    public static final int REQ_CODE = 2001;

    @Override
    public void onReceive(Context context, Intent intent) {
        // Tạo notification channel (Android 8+)
        NotificationManager nm = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Nhắc nhở hằng ngày",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Nhắc nhở nhập chi tiêu hằng ngày");
            nm.createNotificationChannel(ch);
        }

        Intent openApp = new Intent(context, SplashActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(context, 0, openApp, flags);

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Quản lý Thu Chi")
                .setContentText("Đừng quên nhập chi tiêu hôm nay bạn nhé!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build();
        nm.notify(NOTIF_ID, notification);

        // Đặt lại cho ngày tiếp theo (lặp hằng ngày)
        scheduleNext(context);
    }

    private void scheduleNext(Context context) {
        SessionManager sm = new SessionManager(context);
        if (!sm.isReminderEnabled()) return;
        setDailyReminder(context, sm.getReminderHour(), sm.getReminderMin());
    }

    public static void setDailyReminder(Context context, int hour, int minute) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(context, REQ_CODE, intent, flags);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        am.setRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, pi);
    }

    public static void cancelReminder(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(context, REQ_CODE, intent, flags);
        am.cancel(pi);
    }
}
