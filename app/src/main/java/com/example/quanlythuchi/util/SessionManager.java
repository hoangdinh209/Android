package com.example.quanlythuchi.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "QuanLyThuChiSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_FULLNAME = "fullName";
    private static final String KEY_REMINDER_ENABLED = "reminderEnabled";
    private static final String KEY_REMINDER_HOUR = "reminderHour";
    private static final String KEY_REMINDER_MIN = "reminderMin";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(int userId, String username, String fullName) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_FULLNAME, fullName);
        editor.apply();
    }

    public boolean isLoggedIn() { return pref.getBoolean(KEY_IS_LOGGED_IN, false); }
    public int getUserId() { return pref.getInt(KEY_USER_ID, -1); }
    public String getUsername() { return pref.getString(KEY_USERNAME, ""); }
    public String getFullName() { return pref.getString(KEY_FULLNAME, ""); }

    public void logout() {
        editor.clear();
        editor.apply();
    }

    // Reminder settings
    public void setReminder(boolean enabled, int hour, int minute) {
        editor.putBoolean(KEY_REMINDER_ENABLED, enabled);
        editor.putInt(KEY_REMINDER_HOUR, hour);
        editor.putInt(KEY_REMINDER_MIN, minute);
        editor.apply();
    }

    public boolean isReminderEnabled() { return pref.getBoolean(KEY_REMINDER_ENABLED, false); }
    public int getReminderHour() { return pref.getInt(KEY_REMINDER_HOUR, 20); }
    public int getReminderMin() { return pref.getInt(KEY_REMINDER_MIN, 0); }
}
