package com.abdurrahman.sendmoney;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

public class SMSReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null && intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED")) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                if (pdus != null) {
                    for (Object pdu : pdus) {
                        SmsMessage message = SmsMessage.createFromPdu((byte[]) pdu);
                        String sender = message.getDisplayOriginatingAddress();
                        String body = message.getDisplayMessageBody();

                        Log.d("SMS_RECEIVED", sender + ": " + body);

                        Intent serviceIntent = new Intent(context, SMSService.class);
                        serviceIntent.putExtra("sender", sender);
                        serviceIntent.putExtra("message", body);
                        context.startService(serviceIntent);
                    }
                }
            }
        }
    }
}
