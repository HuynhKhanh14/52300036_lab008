package com.example.studentmanager;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.studentmanager.api.ApiClient;
import com.example.studentmanager.database.AppDatabase;
import com.example.studentmanager.database.StudentDao;
import com.example.studentmanager.models.Student;
import com.example.studentmanager.utils.NetworkUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class StudentDetailActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvAvatarId;
    private TextInputLayout tilName, tilEmail, tilPhone;
    private TextInputEditText etName, etEmail, etPhone;
    private Button btnSave;
    private ProgressBar progressBar;

    private boolean isEdit = false;
    private Student currentStudent;
    private StudentDao studentDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        studentDao = AppDatabase.getInstance(this).studentDao();

        initViews();
        loadIntentData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Lab08");
        }

        tvAvatarId = findViewById(R.id.tvAvatarId);
        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPhone = findViewById(R.id.tilPhone);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);

        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveStudentData();
            }
        });
    }

    private void loadIntentData() {
        isEdit = getIntent().getBooleanExtra("IS_EDIT", false);

        if (isEdit && getIntent().hasExtra("STUDENT")) {
            currentStudent = (Student) getIntent().getSerializableExtra("STUDENT");
            if (currentStudent != null) {
                tvAvatarId.setText(String.valueOf(currentStudent.getId()));
                etName.setText(currentStudent.getName());
                etEmail.setText(currentStudent.getEmail());
                etPhone.setText(currentStudent.getPhone());
            }
        } else {
            // Thêm mới
            tvAvatarId.setText("+");
        }
    }

    private boolean validateInputs(String name, String email, String phone) {
        boolean isValid = true;

        // Reset errors
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);

        // Kiểm tra Tên
        if (TextUtils.isEmpty(name)) {
            tilName.setError("Vui lòng nhập tên sinh viên!");
            isValid = false;
        } else if (name.length() < 2) {
            tilName.setError("Tên sinh viên phải có ít nhất 2 ký tự!");
            isValid = false;
        }

        // Kiểm tra Email
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Vui lòng nhập email!");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email không đúng định dạng (ví dụ: student@gmail.com)!");
            isValid = false;
        }

        // Kiểm tra Số điện thoại
        if (TextUtils.isEmpty(phone)) {
            tilPhone.setError("Vui lòng nhập số điện thoại!");
            isValid = false;
        } else if (!phone.matches("^[0-9+]{8,15}$")) {
            tilPhone.setError("Số điện thoại phải từ 8-15 chữ số!");
            isValid = false;
        }

        return isValid;
    }

    private void saveStudentData() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

        if (!validateInputs(name, email, phone)) {
            return;
        }

        btnSave.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        if (isEdit && currentStudent != null) {
            // Cập nhật thông tin sinh viên
            performUpdate(currentStudent.getId(), name, email, phone);
        } else {
            // Thêm mới sinh viên
            performAdd(name, email, phone);
        }
    }

    private void performAdd(final String name, final String email, final String phone) {
        if (NetworkUtils.isNetworkAvailable(this)) {
            ApiClient.addStudent(name, email, phone, new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            btnSave.setEnabled(true);
                            Toast.makeText(StudentDetailActivity.this, "Lỗi kết nối máy chủ: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    String responseData = response.body() != null ? response.body().string() : "";
                    int newId = (int) (System.currentTimeMillis() % 100000);

                    try {
                        JSONObject json = new JSONObject(responseData);
                        if (json.has("data") && json.getJSONObject("data").has("id")) {
                            newId = json.getJSONObject("data").getInt("id");
                        }
                    } catch (JSONException ignored) {
                    }

                    // Lưu vào Room Cache
                    final Student newStudent = new Student(newId, name, email, phone);
                    studentDao.insert(newStudent);

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(StudentDetailActivity.this, "Thêm sinh viên thành công!", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        }
                    });
                }
            });
        } else {
            // Offline: tạo ID ngẫu nhiên và lưu tạm vào Room
            int offlineId = (int) (System.currentTimeMillis() % 100000);
            Student offlineStudent = new Student(offlineId, name, email, phone);
            studentDao.insert(offlineStudent);

            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Đã lưu tạm vào bộ nhớ thiết bị (Offline)!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        }
    }

    private void performUpdate(final int id, final String name, final String email, final String phone) {
        if (NetworkUtils.isNetworkAvailable(this)) {
            ApiClient.updateStudent(id, name, email, phone, new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            btnSave.setEnabled(true);
                            Toast.makeText(StudentDetailActivity.this, "Lỗi kết nối: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {
                    // Cập nhật Room Cache
                    Student updated = new Student(id, name, email, phone);
                    studentDao.update(updated);

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(StudentDetailActivity.this, "Cập nhật sinh viên thành công!", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        }
                    });
                }
            });
        } else {
            // Offline update
            Student updated = new Student(id, name, email, phone);
            studentDao.update(updated);

            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Đã cập nhật vào bộ nhớ máy (Offline)!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
