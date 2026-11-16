package com.example.studentmanager.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanager.R;
import com.example.studentmanager.models.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> studentList = new ArrayList<>();
    private OnItemDoubleClickListener doubleClickListener;
    private OnItemLongClickListener longClickListener;

    public interface OnItemDoubleClickListener {
        void onDoubleClicked(Student student, int position);
    }

    public interface OnItemLongClickListener {
        void onLongClicked(Student student, int position, View view);
    }

    public StudentAdapter(OnItemDoubleClickListener doubleClickListener, OnItemLongClickListener longClickListener) {
        this.doubleClickListener = doubleClickListener;
        this.longClickListener = longClickListener;
    }

    public void setData(List<Student> list) {
        this.studentList = (list != null) ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<Student> getData() {
        return studentList;
    }

    public void removeStudentAt(int position) {
        if (position >= 0 && position < studentList.size()) {
            studentList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, studentList.size() - position);
        }
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.bind(student, position);
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public class StudentViewHolder extends RecyclerView.ViewHolder {

        private TextView tvName;
        private TextView tvEmail;
        private TextView tvPhone;

        private long lastClickTime = 0;
        private static final long DOUBLE_CLICK_TIME_DELTA = 350; // ms

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
        }

        public void bind(final Student student, final int position) {
            tvName.setText(student.getName());
            tvEmail.setText(student.getEmail());
            tvPhone.setText(student.getPhone());

            // Xử lý Double Click
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    long clickTime = System.currentTimeMillis();
                    if (clickTime - lastClickTime < DOUBLE_CLICK_TIME_DELTA) {
                        // Phát hiện Double Click
                        if (doubleClickListener != null) {
                            doubleClickListener.onDoubleClicked(student, getAdapterPosition());
                        }
                        lastClickTime = 0;
                    } else {
                        lastClickTime = clickTime;
                    }
                }
            });

            // Xử lý Long Click (Nhấn và giữ để hiển thị Context Menu)
            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (longClickListener != null) {
                        longClickListener.onLongClicked(student, getAdapterPosition(), v);
                        return true;
                    }
                    return false;
                }
            });
        }
    }
}
