package com.example.attendanceapp;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText etCourseName, etDate;
    Button btnStartAttendance, btnViewHistory;
    public static ArrayList<String> savedRecords = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCourseName = findViewById(R.id.etCourseName);
        etDate = findViewById(R.id.etDate);
        btnStartAttendance = findViewById(R.id.btnStartAttendance);
        btnViewHistory = findViewById(R.id.btnViewHistory);

        // Open Calendar Picker on Date click
        etDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, selectedYear, selectedMonth, selectedDay) ->
                            etDate.setText(selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear),
                    year, month, day);
            datePickerDialog.show();
        });

        btnStartAttendance.setOnClickListener(v -> {
            String course = etCourseName.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (course.isEmpty()) {
                etCourseName.setError("Please enter course name");
                return;
            }
            if (date.isEmpty()) {
                Toast.makeText(this, "Please select a date first", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(MainActivity.this, AttendanceActivity.class);
            intent.putExtra("COURSE_NAME", course);
            intent.putExtra("DATE", date);
            startActivity(intent);
        });

        btnViewHistory.setOnClickListener(v -> {
            if (savedRecords.isEmpty()) {
                new AlertDialog.Builder(this)
                        .setTitle("Attendance History")
                        .setMessage("No attendance records saved yet in this session.")
                        .setPositiveButton("OK", null)
                        .show();
            } else {
                StringBuilder allHistory = new StringBuilder();
                for (String record : savedRecords) {
                    allHistory.append(record).append("\n------------------\n");
                }
                new AlertDialog.Builder(this)
                        .setTitle("Saved Attendance History")
                        .setMessage(allHistory.toString())
                        .setPositiveButton("Close", null)
                        .show();
            }
        });
    }
}