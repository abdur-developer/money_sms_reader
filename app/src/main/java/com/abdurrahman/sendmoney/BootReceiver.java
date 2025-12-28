package com.abdurrahman.sendmoney;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null && intent.getAction().equals("android.intent.action.BOOT_COMPLETED")) {
            // You can auto-start a service if needed
            Log.d("BOOT", "Boot Completed - can start service if needed");
        }
    }
}