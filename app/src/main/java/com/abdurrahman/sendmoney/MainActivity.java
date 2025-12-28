package com.abdurrahman.sendmoney;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    public static final String BASE_URL = "https://onepay.website/api/";
    private int permissionIndex = 0;
    private final String[] permissionsToRequest = {
            android.Manifest.permission.RECEIVE_SMS,
            android.Manifest.permission.SEND_SMS,
            android.Manifest.permission.READ_SMS,
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ? android.Manifest.permission.POST_NOTIFICATIONS : null
    };
    Button notification, battery, add;
    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        preferences = getSharedPreferences("app_prefs", MODE_PRIVATE);

        //logined();

        notification = findViewById(R.id.notification);
        battery = findViewById(R.id.battery);
        add = findViewById(R.id.add);


        requestNextPermission();
        offBattery();
        add.setOnClickListener(v -> showBottomSheetDialog());
        /*findViewById(R.id.login).setOnClickListener(v -> {
            EditText deviceKey = findViewById(R.id.deviceKey);
            String deviceKeyText = deviceKey.getText().toString().trim();
            if (deviceKeyText.isEmpty()) {
                deviceKey.setError("Device Key cannot be empty");
            }else {
                StringRequest stringRequest = new StringRequest(
                        com.android.volley.Request.Method.POST,
                        BASE_URL+"update_device.php", // Replace with your API URL
                        response -> {
                            if(response.contains("success")) {
                                SharedPreferences.Editor editor = preferences.edit();
                                editor.putBoolean("isSuccess", true);
                                editor.putString("device_key", deviceKeyText);
                                editor.apply();
                                logined();
                            } else {
                                deviceKey.setError("Login failed. Please try again.");
                            }
                        },
                        error -> {
                            deviceKey.setError("Login failed. Please try again.");
                        }) {
                    @Override
                    protected Map<String, String> getParams() {
                        Map<String, String> params = new HashMap<>();
                        params.put("device_key", deviceKeyText);
                        params.put("device_id", getThisDeviceId());
                        return params;
                    }
                };
                RequestQueue queue = Volley.newRequestQueue(this);
                queue.add(stringRequest);
            }
        });*/
    }

    /*private void logined() {
        if(preferences.getBoolean("isSuccess", false)){
            findViewById(R.id.lay_first).setVisibility(View.VISIBLE);
            findViewById(R.id.lay_second).setVisibility(View.GONE);
        }
    }*/

    /*@SuppressLint("HardwareIds")
    private String getThisDeviceId(){
        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        return deviceId != null ? deviceId : "unknown_device";
    }*/
    private void showBottomSheetDialog() {
        CardBottomSheetFragment bottomSheet = new CardBottomSheetFragment();
        bottomSheet.show(getSupportFragmentManager(), bottomSheet.getTag());
    }

    private void requestNextPermission() {
        while (permissionIndex < permissionsToRequest.length) {
            String permission = permissionsToRequest[permissionIndex];
            permissionIndex++;
            if (permission != null && ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{permission}, 100);
                return;
            }
        }
        checkNotificationListenerPermission();
        createNotificationChannel();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        requestNextPermission();
    }

    private void checkNotificationListenerPermission() {
        if (!Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners")
                .contains(getPackageName())) {
            notification.setOnClickListener(v -> alert(
                    new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"),
                    "Ensure notifications are allowed for your SMS app."
            ));
        } else {
            notification.setVisibility(View.GONE);
        }
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel("my_channel_id", "My Channel", NotificationManager.IMPORTANCE_DEFAULT);
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }

    private void alert(Intent intent, String message) {
        new AlertDialog.Builder(this)
                .setTitle("Update Settings")
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> startActivity(intent))
                .show();
    }

    private void offBattery() {
        Intent intent = new Intent();
        String packageName = getPackageName();
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            intent.setAction(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + packageName));
            battery.setOnClickListener(v ->
                    alert(intent, "Ensure notifications are allowed for your SMS app.\nAlso disable battery optimization."));
        } else battery.setVisibility(View.GONE);
    }


}