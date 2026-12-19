package com.example.attendanceapp;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    List<Student> studentList;
    List<Student> fullList;

    public StudentAdapter(List<Student> studentList) {
        this.studentList = studentList;
        this.fullList = new ArrayList<>(studentList);
    }

    public void updateFullList(List<Student> newList) {
        this.fullList = new ArrayList<>(newList);
    }

    public void filter(String text) {
        studentList.clear();
        if (text.isEmpty()) {
            studentList.addAll(fullList);
        } else {
            text = text.toLowerCase();
            for (Student item : fullList) {
                if (item.name.toLowerCase().contains(text) || item.id.contains(text)) {
                    studentList.add(item);
                }
            }
        }
        notifyDataSetChanged();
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
        holder.tvName.setText(student.name);
        holder.tvId.setText("ID: " + student.id);

        holder.cbPresent.setOnCheckedChangeListener(null);
        holder.cbPresent.setChecked(student.isPresent);

        holder.cbPresent.setOnCheckedChangeListener((buttonView, isChecked) -> {
            student.isPresent = isChecked;
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvId;
        CheckBox cbPresent;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvId = itemView.findViewById(R.id.tvStudentId);
            cbPresent = itemView.findViewById(R.id.cbPresent);
        }
    }
}
