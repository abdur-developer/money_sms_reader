package com.abdurrahman.sendmoney;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.IBinder;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;

public class SMSService extends Service {
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String sender = intent.getStringExtra("sender");
        String message = intent.getStringExtra("message");

        sendToServer(sender, message, "sms service", this);
        return START_NOT_STICKY;
    }

    public static void sentNotification(String type, String response, Context context) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "my_channel_id")
                .setSmallIcon(R.drawable.ic_launcher_foreground)  // Ensure you have this icon in your drawable
                .setContentTitle(Objects.equals(type, "success") ? "Save message": "Error")
                .setContentText(response)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(1, builder.build());
        }

    }

    public static void sendToServer(String sender, String message, String from, Context context) {
        String url = MainActivity.BASE_URL + "update_info.php";
        RequestQueue queue = Volley.newRequestQueue(context);

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("password", "1234567890");
            jsonObject.put("senderNum", sender);
            jsonObject.put("message", message);
            jsonObject.put("from", from);
        } catch (Exception ignored) {
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonObject,
                response -> {
                    try {
                        String responseString = (String) response.get("message");
                        String type = (String) response.get("type");
                        sentNotification(type, responseString, context);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }, error -> {}
        );

        queue.add(request);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}