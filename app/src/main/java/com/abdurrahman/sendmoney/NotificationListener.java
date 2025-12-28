package com.abdurrahman.sendmoney;

import android.app.Notification;
import android.app.Service;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

public class NotificationListener extends NotificationListenerService {

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        Notification notification = sbn.getNotification();
        if (notification == null) return;

        Bundle extras = notification.extras;
        String packageName = sbn.getPackageName();

        if (packageName.equals("com.android.messaging") || packageName.equals("com.google.android.apps.messaging")) {
            String title = extras.getString(Notification.EXTRA_TITLE); // sender
            CharSequence text = extras.getCharSequence(Notification.EXTRA_TEXT); // message

            Log.d("Notify", "SMS from: " + title + ", message: " + text);

            // এখানে আপনি server এ পাঠাতে পারেন
            SMSService.sendToServer(title, text != null ? text.toString() : "", "notification listener", getApplicationContext());
        }

    }


}
