package com.qnetexam.qnetexan.notification;

import android.content.Context;
import android.content.SharedPreferences;

public final class NotificationSettings {
    public static final String PREFS_NAME = "daily alarm";
    public static final String MODE_FAVORITES_FIRST = "favorites_first";
    public static final String MODE_RANDOM_ALL = "random_all";
    public static final String MODE_FAVORITES_ONLY = "favorites_only";
    public static final String SCOPE_ALL = "__all__";

    private static final String KEY_ENABLED = "notification_enabled";
    private static final String KEY_HOUR = "notification_hour";
    private static final String KEY_MINUTE = "notification_minute";
    private static final String KEY_MODE = "notification_mode";
    private static final String KEY_SUBJECT = "notification_subject";
    private static final String KEY_CATEGORY = "notification_category";
    private static final String KEY_NEXT_NOTIFY_TIME = "nextNotifyTime";

    private static final int DEFAULT_HOUR = 20;
    private static final int DEFAULT_MINUTE = 0;

    private NotificationSettings() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ENABLED, false);
    }

    public static int getHour(Context context) {
        return prefs(context).getInt(KEY_HOUR, DEFAULT_HOUR);
    }

    public static int getMinute(Context context) {
        return prefs(context).getInt(KEY_MINUTE, DEFAULT_MINUTE);
    }

    public static String getMode(Context context) {
        String value = prefs(context).getString(KEY_MODE, MODE_FAVORITES_FIRST);
        return value == null ? MODE_FAVORITES_FIRST : value;
    }

    public static String getSubjectScope(Context context) {
        String value = prefs(context).getString(KEY_SUBJECT, SCOPE_ALL);
        return value == null ? SCOPE_ALL : value;
    }

    public static String getCategoryScope(Context context) {
        return prefs(context).getString(KEY_CATEGORY, null);
    }

    public static long getNextNotifyTime(Context context) {
        return prefs(context).getLong(KEY_NEXT_NOTIFY_TIME, 0L);
    }

    public static void save(
            Context context,
            boolean enabled,
            int hour,
            int minute,
            String mode,
            String subjectScope,
            String categoryScope
    ) {
        SharedPreferences.Editor editor = prefs(context).edit()
                .putBoolean(KEY_ENABLED, enabled)
                .putInt(KEY_HOUR, hour)
                .putInt(KEY_MINUTE, minute)
                .putString(KEY_MODE, mode)
                .putString(KEY_SUBJECT, subjectScope);

        if (categoryScope == null || categoryScope.isBlank()) {
            editor.remove(KEY_CATEGORY);
        } else {
            editor.putString(KEY_CATEGORY, categoryScope);
        }
        editor.apply();
    }

    public static void setNextNotifyTime(Context context, long nextNotifyTimeMillis) {
        prefs(context).edit().putLong(KEY_NEXT_NOTIFY_TIME, nextNotifyTimeMillis).apply();
    }

    public static void clearNextNotifyTime(Context context) {
        prefs(context).edit().remove(KEY_NEXT_NOTIFY_TIME).apply();
    }
}
