package com.example.sender;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public static final String ACTION_CUSTOM_BROADCAST = "com.example.broadcast.ACTION_MY_MESSAGE";
    public static final String EXTRA_MESSAGE = "EXTRA_MESSAGE";
    // Permission tùy biến nhằm bảo mật, chỉ Receiver có permission này mới nhận được
    public static final String CUSTOM_PERMISSION = "com.example.broadcast.PERMISSION_PRIVATE_BROADCAST";
    public static final String RECEIVER_PACKAGE = "com.example.receiver";

    private EditText etMessage;
    private Button btnSend;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        tvStatus = findViewById(R.id.tvStatus);

        btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendBroadcastMessage();
            }
        });
    }

    private void sendBroadcastMessage() {
        String message = etMessage.getText().toString().trim();
        if (message.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập nội dung thông điệp!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra xem Receiver App đã được cài và đã được cấp permission chưa
        PackageManager pm = getPackageManager();
        try {
            pm.getPackageInfo(RECEIVER_PACKAGE, 0);
            int permCheck = pm.checkPermission(CUSTOM_PERMISSION, RECEIVER_PACKAGE);
            if (permCheck != PackageManager.PERMISSION_GRANTED) {
                tvStatus.setText("⚠️ Receiver App chưa được cấp quyền!\n"
                        + "Nguyên nhân: Bạn đã cài Receiver TRƯỚC Sender.\n"
                        + "Cách sửa: Gỡ (Uninstall) Receiver App trên máy ảo, rồi chạy lại Receiver từ Android Studio!");
                Toast.makeText(this, "Hãy gỡ Receiver App rồi Run lại để nhận Permission!", Toast.LENGTH_LONG).show();
                return;
            }
        } catch (PackageManager.NameNotFoundException e) {
            tvStatus.setText("⚠️ Không tìm thấy app com.example.receiver trên máy ảo!\nHãy chạy project Receiver trước khi gửi.");
            Toast.makeText(this, "Chưa cài đặt Receiver App!", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(ACTION_CUSTOM_BROADCAST);
        intent.putExtra(EXTRA_MESSAGE, message);
        intent.setPackage(RECEIVER_PACKAGE);
        intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);

        // Gửi broadcast kèm theo Custom Permission (Yêu cầu nâng cao)
        // Chỉ app nào khai báo uses-permission này mới nhận được broadcast
        sendBroadcast(intent, CUSTOM_PERMISSION);

        tvStatus.setText("Đã gửi broadcast lúc: " + new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date())
                + "\nNội dung: " + message
                + "\nPermission: " + CUSTOM_PERMISSION);
        Toast.makeText(this, "Đã gửi Broadcast thành công!", Toast.LENGTH_SHORT).show();
    }
}
