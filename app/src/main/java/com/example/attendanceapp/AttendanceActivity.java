package com.example.attendanceapp;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AttendanceActivity extends AppCompatActivity {

    TextView tvHeaderInfo;
    RecyclerView rvStudents;
    Button btnSaveAttendance, btnAddStudent;
    EditText etNewStudentName, etSearchStudent;
    CheckBox cbSelectAll;
    List<Student> students;
    StudentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        tvHeaderInfo = findViewById(R.id.tvHeaderInfo);
        rvStudents = findViewById(R.id.rvStudents);
        btnSaveAttendance = findViewById(R.id.btnSaveAttendance);
        btnAddStudent = findViewById(R.id.btnAddStudent);
        etNewStudentName = findViewById(R.id.etNewStudentName);
        etSearchStudent = findViewById(R.id.etSearchStudent);
        cbSelectAll = findViewById(R.id.cbSelectAll);

        String course = getIntent().getStringExtra("COURSE_NAME");
        String date = getIntent().getStringExtra("DATE");
        tvHeaderInfo.setText("Course: " + course + " | Date: " + date);

        students = new ArrayList<>();
        students.add(new Student("Fady Ibrahim Abdelsayed", "202420085"));
        students.add(new Student("Girgis Samuel Gabra", "202420226"));
        students.add(new Student("Andrawes Magdy Thabet Iscarous", "202320314"));
        students.add(new Student("Michael Emad Younan Iscarous", "202420099"));

        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(students);
        rvStudents.setAdapter(adapter);

        // Live Search Filter
        etSearchStudent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Select All Checkbox
        cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            for (Student s : students) {
                s.isPresent = isChecked;
            }
            adapter.notifyDataSetChanged();
        });

        // Add New Student Button
        btnAddStudent.setOnClickListener(v -> {
            String newName = etNewStudentName.getText().toString().trim();
            if (newName.isEmpty()) {
                etNewStudentName.setError("Enter student name");
                return;
            }
            String randomId = "202420" + (100 + students.size());
            Student newStudent = new Student(newName, randomId);
            students.add(newStudent);
            adapter.updateFullList(students);
            adapter.notifyItemInserted(students.size() - 1);
            etNewStudentName.setText("");
            Toast.makeText(this, "Student added!", Toast.LENGTH_SHORT).show();
        });

        // Save Attendance Button
        btnSaveAttendance.setOnClickListener(v -> {
            int presentCount = 0;
            StringBuilder presentNames = new StringBuilder();
            StringBuilder csvBuilder = new StringBuilder("Student Name,Student ID,Status\n");

            for (Student s : students) {
                if (s.isPresent) {
                    presentCount++;
                    presentNames.append("• ").append(s.name).append(" (").append(s.id).append(")\n");
                    csvBuilder.append(s.name).append(",").append(s.id).append(",Present\n");
                } else {
                    csvBuilder.append(s.name).append(",").append(s.id).append(",Absent\n");
                }
            }

            int absentCount = students.size() - presentCount;

            // Save to session history
            String recordSummary = "Course: " + course + " (" + date + ")\nPresent: " + presentCount + " | Absent: " + absentCount;
            MainActivity.savedRecords.add(recordSummary);

            Toast.makeText(this, "Attendance saved successfully!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(AttendanceActivity.this, HistoryActivity.class);
            intent.putExtra("COURSE_NAME", course);
            intent.putExtra("DATE", date);
            intent.putExtra("PRESENT_COUNT", presentCount);
            intent.putExtra("ABSENT_COUNT", absentCount);
            intent.putExtra("PRESENT_LIST", presentNames.toString());
            intent.putExtra("CSV_DATA", csvBuilder.toString());
            startActivity(intent);
        });
    }
}