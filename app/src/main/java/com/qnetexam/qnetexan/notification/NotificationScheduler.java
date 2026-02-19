package com.qnetexam.qnetexan.notification;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import com.qnetexam.qnetexan.AlarmReceiver;
import com.qnetexam.qnetexan.DeviceBootReceiver;

import java.util.Calendar;

public final class NotificationScheduler {
    private NotificationScheduler() {
    }

    public static void scheduleNext(Context context) {
        int hour = NotificationSettings.getHour(context);
        int minute = NotificationSettings.getMinute(context);

        Calendar now = Calendar.getInstance();
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, hour);
        next.set(Calendar.MINUTE, minute);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        if (!next.after(now)) {
            next.add(Calendar.DATE, 1);
        }

        scheduleAt(context, next.getTimeInMillis());
        setBootReceiverEnabled(context, true);
    }

    public static void scheduleAt(Context context, long triggerAtMillis) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent pendingIntent = getAlarmPendingIntent(context, PendingIntent.FLAG_UPDATE_CURRENT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }

        NotificationSettings.setNextNotifyTime(context, triggerAtMillis);
    }

    public static void cancel(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(getAlarmPendingIntent(context, PendingIntent.FLAG_UPDATE_CURRENT));
        }
        NotificationSettings.clearNextNotifyTime(context);
        setBootReceiverEnabled(context, false);
    }

    private static PendingIntent getAlarmPendingIntent(Context context, int extraFlags) {
        Intent alarmIntent = new Intent(context, AlarmReceiver.class);
        int immutableFlag = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0;
        return PendingIntent.getBroadcast(context, 0, alarmIntent, immutableFlag | extraFlags);
    }

    private static void setBootReceiverEnabled(Context context, boolean enabled) {
        ComponentName receiver = new ComponentName(context, DeviceBootReceiver.class);
        int newState = enabled
                ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
        context.getPackageManager().setComponentEnabledSetting(
                receiver,
                newState,
                PackageManager.DONT_KILL_APP
        );
    }
}
