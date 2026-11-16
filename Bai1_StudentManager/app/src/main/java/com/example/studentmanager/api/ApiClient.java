package com.example.studentmanager.api;

import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import java.util.concurrent.TimeUnit;

public class ApiClient {

    // 10.0.2.2 là địa chỉ IP localhost của máy host nhìn từ Android Emulator
    // Nếu chạy trên điện thoại thật cắm cáp/cùng WiFi, đổi thành IP LAN máy tính (ví dụ http://192.168.1.5/api/)
    public static String BASE_URL = "http://10.0.2.2/api/";

    private static OkHttpClient client;

    public static synchronized OkHttpClient getClient() {
        if (client == null) {
            client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .writeTimeout(10, TimeUnit.SECONDS)
                    .build();
        }
        return client;
    }

    public static void setBaseUrl(String newUrl) {
        if (newUrl != null && !newUrl.endsWith("/")) {
            BASE_URL = newUrl + "/";
        } else {
            BASE_URL = newUrl;
        }
    }

    // 1. Lấy danh sách sinh viên: GET http://10.0.2.2/api/get-students.php
    public static void getStudents(Callback callback) {
        String url = BASE_URL + "get-students.php";
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        getClient().newCall(request).enqueue(callback);
    }

    // 2. Thêm sinh viên mới: POST http://10.0.2.2/api/add-student.php
    public static void addStudent(String name, String email, String phone, Callback callback) {
        String url = BASE_URL + "add-student.php";
        RequestBody formBody = new FormBody.Builder()
                .add("name", name)
                .add("email", email)
                .add("phone", phone)
                .build();

        Request request = new Request.Builder()
                .url(url)
                .post(formBody)
                .build();
        getClient().newCall(request).enqueue(callback);
    }

    // 3. Cập nhật sinh viên: POST http://10.0.2.2/api/update-student.php
    public static void updateStudent(int id, String name, String email, String phone, Callback callback) {
        String url = BASE_URL + "update-student.php";
        RequestBody formBody = new FormBody.Builder()
                .add("id", String.valueOf(id))
                .add("name", name)
                .add("email", email)
                .add("phone", phone)
                .build();

        Request request = new Request.Builder()
                .url(url)
                .post(formBody)
                .build();
        getClient().newCall(request).enqueue(callback);
    }

    // 4. Xóa sinh viên: POST http://10.0.2.2/api/delete-student.php
    public static void deleteStudent(int id, Callback callback) {
        String url = BASE_URL + "delete-student.php";
        RequestBody formBody = new FormBody.Builder()
                .add("id", String.valueOf(id))
                .build();

        Request request = new Request.Builder()
                .url(url)
                .post(formBody)
                .build();
        getClient().newCall(request).enqueue(callback);
    }
}
