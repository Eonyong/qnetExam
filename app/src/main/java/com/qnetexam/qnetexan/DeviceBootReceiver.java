package com.qnetexam.qnetexan;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.qnetexam.qnetexan.notification.NotificationScheduler;
import com.qnetexam.qnetexan.notification.NotificationSettings;

public class DeviceBootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        if (!NotificationSettings.isEnabled(context)) {
            return;
        }
        NotificationScheduler.scheduleNext(context);
    }
}
