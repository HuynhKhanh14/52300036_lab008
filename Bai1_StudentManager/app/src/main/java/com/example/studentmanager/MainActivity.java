package com.example.studentmanager;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.studentmanager.adapters.StudentAdapter;
import com.example.studentmanager.api.ApiClient;
import com.example.studentmanager.database.AppDatabase;
import com.example.studentmanager.database.StudentDao;
import com.example.studentmanager.models.Student;
import com.example.studentmanager.receivers.NetworkChangeReceiver;
import com.example.studentmanager.utils.NetworkUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity implements NetworkChangeReceiver.NetworkChangeListener {

    private static final String TAG = "MainActivity";

    private Toolbar toolbar;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private StudentAdapter adapter;
    private AppDatabase db;
    private StudentDao studentDao;

    private NetworkChangeReceiver networkReceiver;
    private Student selectedStudent; // Cho context menu
    private int selectedPosition = -1;

    private AlertDialog noInternetDialog;
    private boolean hasShownNoInternetDialog = false;

    // ActivityResultLauncher nhận kết quả khi thêm/sửa sinh viên thành công
    private final ActivityResultLauncher<Intent> studentDetailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK) {
                        fetchStudentsFromServerOrCache();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupDatabase();
        setupRecyclerView();

        // Kiểm tra kết nối Internet ban đầu
        if (!NetworkUtils.isNetworkAvailable(this)) {
            showNoInternetDialog();
            loadStudentsFromCache();
        } else {
            fetchStudentsFromServer();
        }

        // Đăng ký BroadcastReceiver bắt sự thay đổi kết nối mạng
        networkReceiver = new NetworkChangeReceiver();
        NetworkChangeReceiver.setListener(this);
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Lab08");
        }

        recyclerView = findViewById(R.id.recyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                fetchStudentsFromServerOrCache();
            }
        });
    }

    private void setupDatabase() {
        db = AppDatabase.getInstance(this);
        studentDao = db.studentDao();
    }

    private void setupRecyclerView() {
        adapter = new StudentAdapter(
                // Double Click Callback: mở màn hình chỉnh sửa
                new StudentAdapter.OnItemDoubleClickListener() {
                    @Override
                    public void onDoubleClicked(Student student, int position) {
                        openEditStudentScreen(student);
                    }
                },
                // Long Click Callback: hiển thị Context Menu
                new StudentAdapter.OnItemLongClickListener() {
                    @Override
                    public void onLongClicked(Student student, int position, View view) {
                        selectedStudent = student;
                        selectedPosition = position;
                        view.showContextMenu();
                    }
                }
        );

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        recyclerView.setAdapter(adapter);

        // Đăng ký Context Menu cho RecyclerView
        registerForContextMenu(recyclerView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        ContextCompat.registerReceiver(this, networkReceiver, filter, ContextCompat.RECEIVER_EXPORTED);
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(networkReceiver);
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        NetworkChangeReceiver.setListener(null);
    }

    // Callback từ NetworkChangeReceiver khi trạng thái mạng thay đổi
    @Override
    public void onNetworkChanged(boolean isConnected) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (isConnected) {
                    if (noInternetDialog != null && noInternetDialog.isShowing()) {
                        noInternetDialog.dismiss();
                    }
                    Toast.makeText(MainActivity.this, "Đã có kết nối Internet. Đang tải dữ liệu...", Toast.LENGTH_SHORT).show();
                    fetchStudentsFromServer();
                } else {
                    showNoInternetDialog();
                }
            }
        });
    }

    private void showNoInternetDialog() {
        if (noInternetDialog != null && noInternetDialog.isShowing()) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Không có kết nối Internet");
        builder.setMessage("Ứng dụng không thể kết nối Internet. Đang chuyển sang chế độ offline và hiển thị dữ liệu lưu tạm (cache) từ bộ nhớ máy.");
        builder.setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.setCancelable(true);
        noInternetDialog = builder.create();
        noInternetDialog.show();
    }

    private void fetchStudentsFromServerOrCache() {
        if (NetworkUtils.isNetworkAvailable(this)) {
            fetchStudentsFromServer();
        } else {
            swipeRefreshLayout.setRefreshing(false);
            loadStudentsFromCache();
            Toast.makeText(this, "Không có mạng! Đang hiển thị từ bộ nhớ tạm (Room Cache)", Toast.LENGTH_SHORT).show();
        }
    }

    // Tải danh sách từ PHP Server bằng OkHttp
    private void fetchStudentsFromServer() {
        progressBar.setVisibility(View.VISIBLE);
        ApiClient.getStudents(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e(TAG, "Lỗi gọi API: " + e.getMessage());
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        Toast.makeText(MainActivity.this, "Không kết nối được Server API. Đang đọc cache...", Toast.LENGTH_SHORT).show();
                        loadStudentsFromCache();
                    }
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!response.isSuccessful()) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            swipeRefreshLayout.setRefreshing(false);
                            loadStudentsFromCache();
                        }
                    });
                    return;
                }

                String responseData = response.body() != null ? response.body().string() : "";
                final List<Student> students = new ArrayList<>();

                try {
                    JSONObject json = new JSONObject(responseData);
                    if (json.has("data")) {
                        JSONArray array = json.getJSONArray("data");
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            int id = obj.getInt("id");
                            String name = obj.getString("name");
                            String email = obj.getString("email");
                            String phone = obj.getString("phone");
                            students.add(new Student(id, name, email, phone));
                        }
                    }

                    // Lưu vào Room Database làm cache (yêu cầu nâng cao)
                    studentDao.deleteAll();
                    studentDao.insertAll(students);

                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            swipeRefreshLayout.setRefreshing(false);
                            updateUIWithStudents(students);
                        }
                    });

                } catch (JSONException e) {
                    Log.e(TAG, "Lỗi parse JSON: " + e.getMessage());
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            swipeRefreshLayout.setRefreshing(false);
                            loadStudentsFromCache();
                        }
                    });
                }
            }
        });
    }

    // Đọc danh sách từ bộ nhớ cache Room Database
    private void loadStudentsFromCache() {
        List<Student> cachedList = studentDao.getAll();
        updateUIWithStudents(cachedList);
    }

    private void updateUIWithStudents(List<Student> list) {
        if (list == null || list.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter.setData(list);
        }
    }

    // Menu Action Bar: Nút "+" thêm sinh viên
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_add) {
            // Mở màn hình thêm sinh viên mới
            Intent intent = new Intent(this, StudentDetailActivity.class);
            intent.putExtra("IS_EDIT", false);
            studentDetailLauncher.launch(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Tạo Context Menu khi nhấn và giữ (Long Click) vào sinh viên
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (selectedStudent != null) {
            menu.setHeaderTitle(selectedStudent.getName());
            menu.add(0, 1, 0, "Edit");
            menu.add(0, 2, 1, "Delete");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedStudent == null) return super.onContextItemSelected(item);

        if (item.getItemId() == 1) {
            // Nhấn 'Edit' -> xử lý tương tự double click
            openEditStudentScreen(selectedStudent);
            return true;
        } else if (item.getItemId() == 2) {
            // Nhấn 'Delete' -> hiển thị dialog xác nhận trước khi xóa
            showDeleteConfirmDialog(selectedStudent, selectedPosition);
            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void openEditStudentScreen(Student student) {
        Intent intent = new Intent(this, StudentDetailActivity.class);
        intent.putExtra("IS_EDIT", true);
        intent.putExtra("STUDENT", student);
        studentDetailLauncher.launch(intent);
    }

    // Dialog xác nhận xóa sinh viên
    private void showDeleteConfirmDialog(final Student student, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete " + student.getName());
        builder.setMessage("Are you sure you want to delete this student?");
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteStudent(student, position);
            }
        });
        builder.create().show();
    }

    private void deleteStudent(final Student student, final int position) {
        progressBar.setVisibility(View.VISIBLE);

        if (NetworkUtils.isNetworkAvailable(this)) {
            // Gọi API phía PHP Server
            ApiClient.deleteStudent(student.getId(), new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(MainActivity.this, "Lỗi kết nối khi xóa: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            // Xóa khỏi Room Cache và RecyclerView
                            studentDao.deleteById(student.getId());
                            adapter.removeStudentAt(position);
                            Toast.makeText(MainActivity.this, "Đã xóa sinh viên: " + student.getName(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        } else {
            // Offline: xóa trong Room Cache
            studentDao.deleteById(student.getId());
            adapter.removeStudentAt(position);
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Đã xóa khỏi bộ nhớ thiết bị (Offline)", Toast.LENGTH_SHORT).show();
        }
    }
}
