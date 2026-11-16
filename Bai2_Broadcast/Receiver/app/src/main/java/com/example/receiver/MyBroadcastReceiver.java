package com.example.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MyBroadcastReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "lab08_broadcast_channel";
    public static final String ACTION_CUSTOM_BROADCAST = "com.example.broadcast.ACTION_MY_MESSAGE";
    public static final String EXTRA_MESSAGE = "EXTRA_MESSAGE";

    public static final String PREFS_NAME = "lab08_receiver_prefs";
    public static final String KEY_MESSAGES = "saved_messages";

    public interface MessageListener {
        void onMessageReceived(String message);
    }

    private static MessageListener messageListener;

    public static void setMessageListener(MessageListener listener) {
        messageListener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && ACTION_CUSTOM_BROADCAST.equals(intent.getAction())) {
            String message = intent.getStringExtra(EXTRA_MESSAGE);
            if (message == null || message.isEmpty()) {
                message = "Đã nhận được thông điệp từ Sender!";
            }

            Log.d("MyBroadcastReceiver", "Nhận được broadcast: " + message);

            // Lưu thông điệp vào SharedPreferences để không bị mất khi mở lại app hoặc bấm Notification
            saveMessageToPrefs(context, message);

            // Cập nhật giao diện nếu MainActivity đang mở
            if (messageListener != null) {
                messageListener.onMessageReceived(message);
            }

            // Hiển thị Notification trên thanh trạng thái hệ thống
            showNotification(context, message);
        }
    }

    private void saveMessageToPrefs(Context context, String message) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String existingJson = prefs.getString(KEY_MESSAGES, "[]");
        JSONArray array;
        try {
            array = new JSONArray(existingJson);
        } catch (Exception e) {
            array = new JSONArray();
        }

        String time = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String formatted = "[" + time + "] " + message;

        // Đưa tin nhắn mới nhất lên đầu danh sách
        JSONArray updated = new JSONArray();
        updated.put(formatted);
        for (int i = 0; i < array.length(); i++) {
            updated.put(array.optString(i));
        }

        prefs.edit().putString(KEY_MESSAGES, updated.toString()).commit();
    }

    private void showNotification(Context context, String message) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Tạo NotificationChannel cho Android 8.0+ (Oreo trở lên)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Thông báo Lab 08 Broadcast",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Kênh nhận thông điệp từ ứng dụng Sender");
            channel.enableVibration(true);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        // Tạo PendingIntent khi bấm vào thông báo sẽ mở MainActivity của Receiver
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0)
        );

        // Xây dựng Notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("2 new messages")
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        } catch (SecurityException e) {
            Log.e("MyBroadcastReceiver", "Thiếu quyền POST_NOTIFICATIONS: " + e.getMessage());
        }
    }
}
