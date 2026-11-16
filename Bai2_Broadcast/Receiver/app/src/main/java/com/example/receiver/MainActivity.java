package com.example.receiver;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements MyBroadcastReceiver.MessageListener {

    private static final int REQUEST_NOTIFICATION_CODE = 101;

    private TextView tvStatus;
    private ListView lvMessages;
    private ArrayList<String> messageList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        lvMessages = findViewById(R.id.lvMessages);

        messageList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, messageList);
        lvMessages.setAdapter(adapter);

        // Xin quyền gửi thông báo trên Android 13+ (TIRAMISU)
        checkNotificationPermission();

        // Đăng ký listener để cập nhật danh sách trực tiếp nếu đang mở màn hình
        MyBroadcastReceiver.setMessageListener(this);

        // Nạp lại lịch sử tin nhắn đã nhận từ SharedPreferences
        loadSavedMessages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        MyBroadcastReceiver.setMessageListener(this);
        loadSavedMessages();
    }

    private void loadSavedMessages() {
        SharedPreferences prefs = getSharedPreferences(MyBroadcastReceiver.PREFS_NAME, MODE_PRIVATE);
        String jsonStr = prefs.getString(MyBroadcastReceiver.KEY_MESSAGES, "[]");

        messageList.clear();
        try {
            JSONArray array = new JSONArray(jsonStr);
            for (int i = 0; i < array.length(); i++) {
                messageList.add(array.getString(i));
            }
        } catch (Exception ignored) {
        }

        adapter.notifyDataSetChanged();
        if (messageList.isEmpty()) {
            tvStatus.setText("Đang chờ thông điệp từ ứng dụng Sender...");
        } else {
            tvStatus.setText("Đã nhận " + messageList.size() + " thông điệp từ Sender.");
        }
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Đã cấp quyền hiển thị thông báo!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Chưa cấp quyền thông báo. App sẽ không hiện pop-up notification trên Android 13+!", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onMessageReceived(final String message) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                loadSavedMessages();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MyBroadcastReceiver.setMessageListener(null);
    }
}
