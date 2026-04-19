package com.example.quanlythuchi.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            SessionManager sm = new SessionManager(context);
            if (sm.isReminderEnabled()) {
                ReminderReceiver.setDailyReminder(context,
                        sm.getReminderHour(), sm.getReminderMin());
            }
        }
    }
}
