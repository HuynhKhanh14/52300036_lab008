# BÁO CÁO & HƯỚNG DẪN CÀI ĐẶT CHẠY LAB 08
**Môn học:** Phát triển ứng dụng di động (Mobile Application Development)  
**Mã số sinh viên:** 52300036  
**Tuần 08:** Gọi API OkHttp / Retrofit, Room Cache, BroadcastReceiver, Permissions & Notifications  
**Giảng viên:** ThS. Mai Văn Mạnh - Trường Đại học Tôn Đức Thắng (TDTU)  

---

## 📁 CẤU TRÚC THƯ MỤC NỘP BÀI (`52300036_lab08`)

```
52300036_lab08/
├── api/                                      # Thư mục PHP Backend & Database
│   ├── connection.php                        # Kết nối MySQL (host: localhost, db: students)
│   ├── students.sql                          # File SQL tạo bảng & chèn 7 dữ liệu mẫu
│   ├── get-students.php                      # API trả về danh sách JSON
│   ├── add-student.php                       # API thêm sinh viên mới (POST)
│   ├── update-student.php                    # API cập nhật sinh viên (POST)
│   └── delete-student.php                    # API xóa sinh viên (POST)
│
├── Bai1_StudentManager/                      # Project Android Studio Bài 1
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   └── app/
│       ├── build.gradle.kts                  # Cấu hình OkHttp 4.9.0 & Room Database
│       └── src/main/
│           ├── AndroidManifest.xml           # Cấp quyền INTERNET, ACCESS_NETWORK_STATE, usesCleartextTraffic
│           ├── java/com/example/studentmanager/
│           │   ├── models/Student.java       # Model Entity Room & Data Transfer
│           │   ├── database/StudentDao.java  # Room DAO (insert, update, delete, getAll)
│           │   ├── database/AppDatabase.java # Room Database Singleton Cache
│           │   ├── api/ApiClient.java        # Xử lý OkHttp (GET, POST add, update, delete)
│           │   ├── adapters/StudentAdapter.java # RecyclerView Adapter: Double-click & Long-click
│           │   ├── receivers/NetworkChangeReceiver.java # Lắng nghe thay đổi kết nối mạng
│           │   ├── utils/NetworkUtils.java   # Hàm tiện ích kiểm tra mạng
│           │   ├── MainActivity.java         # Màn hình chính: Toolbar '+', Context Menu, Dialog xóa
│           │   └── StudentDetailActivity.java# Màn hình thêm/sửa với TextInputLayout & Validate
│           └── res/
│               ├── layout/activity_main.xml
│               ├── layout/activity_student_detail.xml
│               ├── layout/item_student.xml
│               ├── menu/main_menu.xml
│               └── values/ (colors, strings, themes)
│
├── Bai2_Broadcast/                           # Bài 2: Hai ứng dụng độc lập
│   ├── Sender/                               # Project Android Studio Sender
│   │   ├── app/src/main/AndroidManifest.xml  # Khai báo <permission> bảo mật
│   │   ├── app/src/main/java/com/example/sender/MainActivity.java # Gửi broadcast với permission
│   │   └── app/src/main/res/layout/activity_main.xml
│   └── Receiver/                             # Project Android Studio Receiver
│       ├── app/src/main/AndroidManifest.xml  # Khai báo <uses-permission> & BroadcastReceiver
│       ├── app/src/main/java/com/example/receiver/MainActivity.java # Cấp quyền Android 13+
│       ├── app/src/main/java/com/example/receiver/MyBroadcastReceiver.java # Tạo & bắn Notification
│       └── app/src/main/res/layout/activity_main.xml
│
└── HD_CAI_DAT_VA_CHAY.md                     # Tài liệu hướng dẫn này
```

---

## 🛠️ HƯỚNG DẪN THIẾT LẬP PHÍA SERVER (XAMPP & MYSQL)

1. **Khởi động XAMPP:**
   - Mở **XAMPP Control Panel**, nhấn **Start** cho 2 dịch vụ: **Apache** và **MySQL**.

2. **Chép thư mục API vào htdocs:**
   - Sao chép toàn bộ thư mục `api` vào thư mục `C:\xampp\htdocs\api` (hoặc `/opt/lampp/htdocs/api` trên macOS/Linux).

3. **Tạo Database và Import dữ liệu mẫu:**
   - Mở trình duyệt web truy cập: `http://localhost/phpmyadmin`
   - Tạo cơ sở dữ liệu mới với tên: **`students`** (Collation: `utf8mb4_general_ci`).
   - Chọn database `students`, bấm thẻ **Import** -> Chọn tập tin `api/students.sql` -> Nhấn **Go** (Thực hiện).
   - Kiểm tra bảng `students` sẽ thấy 7 dòng dữ liệu từ `Student 1` đến `Student 7`.

4. **Kiểm tra API trên trình duyệt máy tính:**
   - Truy cập: `http://localhost/api/get-students.php`
   - Kết quả trả về JSON hợp lệ:
     ```json
     {
       "status": "success",
       "data": [
         {"id": 1, "name": "Student 1", "email": "student1@gmail.com", "phone": "18001001"},
         ...
       ]
     }
     ```

> **Lưu ý quan trọng về IP máy ảo Android:**
> - Máy ảo Android Emulator truy cập vào localhost của máy tính thông qua địa chỉ IP: **`http://10.0.2.2/api/`** (đã được cấu hình sẵn trong `ApiClient.java`).
> - Nếu chạy trên điện thoại thật (kết nối cáp USB hoặc chung WiFi), thay `10.0.2.2` bằng IP LAN của máy tính (ví dụ: `http://192.168.1.15/api/`).

---

## 📱 HƯỚNG DẪN CHẠY BÀI 1 (StudentManager) TRÊN ANDROID STUDIO

1. Khởi động **Android Studio**, chọn **File -> Open...** -> Trỏ tới thư mục `52300036_lab08/Bai1_StudentManager`.
2. Đợi Gradle Sync hoàn tất tải các thư viện (OkHttp, Room, Material Components).
3. Chọn máy ảo Android (Pixel 4 / Pixel 6 / Pixel 7 chạy Android 10, 11, 12, 13, 14).
4. Nhấn **Run (Shift + F10)** để cài đặt ứng dụng lên máy ảo.

### Các tính năng đã hiện thực đầy đủ:
- **Hiển thị danh sách:** RecyclerView nạp dữ liệu từ PHP Server qua OkHttp (`get-students.php`).
- **Thêm sinh viên:** Nhấn dấu `+` trên Toolbar -> Mở màn hình phụ -> Nhập Name, Email, Phone -> Nhấn `SAVE` -> Gửi POST lên `add-student.php` và tự động cập nhật lại danh sách.
- **Chỉnh sửa sinh viên (Double click):** Nhấp đúp chuột/chạm 2 lần nhanh vào một item bất kỳ -> Màn hình phụ mở ra với đầy đủ thông tin cũ -> Chỉnh sửa và bấm `SAVE`.
- **Context Menu & Xóa (Long click):**
  - Nhấn giữ lâu vào một sinh viên -> Hiện Context Menu với 2 lựa chọn: **Edit** và **Delete**.
  - Nếu chọn **Edit**: mở màn hình chỉnh sửa như khi nhấp đúp.
  - Nếu chọn **Delete**: Hiện hộp thoại AlertDialog xác nhận:
    - Tiêu đề: *Delete Student X*
    - Nội dung: *Are you sure you want to delete this student?*
    - 2 nút: *NO* và *YES*.
    - Khi chọn *YES*: Gọi API `delete-student.php`, xóa trong Room Cache và xóa item khỏi RecyclerView ngay lập tức.
- **Kiểm tra tính hợp lệ dữ liệu (Validation):**
  - Name: Không được để trống, tối thiểu 2 ký tự.
  - Email: Kiểm tra đúng cấu trúc regex email (`user@domain.com`).
  - Phone: Kiểm tra chỉ chứa số điện thoại (từ 8 đến 15 số).
  - Báo lỗi trực tiếp trên `TextInputLayout` (`til.setError(...)`).
- **Xử lý mạng và Offline (Yêu cầu nâng cao):**
  - Khi mở ứng dụng không có mạng: Hiện Dialog cảnh báo *"Không có kết nối Internet"*, tự động lấy dữ liệu từ **Room Database cache** để hiển thị (không bị màn hình trắng).
  - Sử dụng `NetworkChangeReceiver`: Ngay khi bật lại WiFi/3G, ứng dụng tự động lắng nghe broadcast mạng và tải lại danh sách mới nhất từ server!

---

## 📡 HƯỚNG DẪN CHẠY BÀI 2 (Sender & Receiver)

1. Mở **Android Studio**:
   - Chạy project `Bai2_Broadcast/Sender` lên máy ảo **TRƯỚC** (để hệ điều hành Android đăng ký Custom Permission).
   - Tiếp theo chạy project `Bai2_Broadcast/Receiver` lên cùng máy ảo đó.
   - Nhấn cho phép cấp quyền hiển thị Notification (nếu dùng Android 13+).
   - *(Lưu ý: Nếu trước đó bạn lỡ cài `Receiver` trước `Sender`, hãy gỡ cài đặt `Receiver App` trên máy ảo rồi chạy lại `Receiver` để Android cấp quyền.)*
2. Trong app **Sender**:
   - Nhập chuỗi thông điệp vào ô (hoặc để mặc định).
   - Nhấn nút **GỬI BROADCAST SANG RECEIVER**.
3. Kiểm tra app **Receiver**:
   - Ngay lập tức một thông báo **Notification** xuất hiện trên thanh thông báo với tiêu đề *"2 new messages"* và nội dung tin nhắn.
   - Trên màn hình app Receiver, danh sách lịch sử tin nhắn nhận được sẽ cập nhật thời gian thực.

### Yêu cầu nâng cao (Permission trong Broadcast Receiver):
- Trong `Sender`:
  - Khai báo `<permission android:name="com.example.broadcast.PERMISSION_PRIVATE_BROADCAST" android:protectionLevel="normal" />`
  - Gửi broadcast: `sendBroadcast(intent, "com.example.broadcast.PERMISSION_PRIVATE_BROADCAST");`
- Trong `Receiver`:
  - Khai báo `<uses-permission android:name="com.example.broadcast.PERMISSION_PRIVATE_BROADCAST" />`
  - Đăng ký receiver trong `AndroidManifest.xml` với thuộc tính `android:permission="com.example.broadcast.PERMISSION_PRIVATE_BROADCAST"`.
- **Kết quả:** Chỉ có ứng dụng Receiver có quyền này mới nhận được thông điệp; các ứng dụng của bên thứ 3 khác trên thiết bị không có quyền sẽ bị Android chặn, đảm bảo an toàn bảo mật tuyệt đối!
