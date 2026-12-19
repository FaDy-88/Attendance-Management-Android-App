package com.example.attendanceapp;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    TextView tvSummaryDetails, tvPresentStudents;
    Button btnConfirmReport, btnExportExcel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        tvSummaryDetails = findViewById(R.id.tvSummaryDetails);
        tvPresentStudents = findViewById(R.id.tvPresentStudents);
        btnConfirmReport = findViewById(R.id.btnConfirmReport);
        btnExportExcel = findViewById(R.id.btnExportExcel);

        String course = getIntent().getStringExtra("COURSE_NAME");
        String date = getIntent().getStringExtra("DATE");
        int presentCount = getIntent().getIntExtra("PRESENT_COUNT", 0);
        int absentCount = getIntent().getIntExtra("ABSENT_COUNT", 0);
        String presentList = getIntent().getStringExtra("PRESENT_LIST");
        String csvData = getIntent().getStringExtra("CSV_DATA");

        String summary = "Course: " + course + "\n"
                + "Date: " + date + "\n\n"
                + "Present: " + presentCount + " students\n"
                + "Absent: " + absentCount + " students";

        tvSummaryDetails.setText(summary);

        if (presentList == null || presentList.isEmpty()) {
            tvPresentStudents.setText("No students attended on this date.");
        } else {
            tvPresentStudents.setText(presentList);
        }

        // Bonus: Export to Excel (CSV Share)
        btnExportExcel.setOnClickListener(v -> {
            String fullReport = "Course: " + course + " | Date: " + date + "\n\n" + csvData;
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/csv");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, course + "_Attendance_" + date + ".csv");
            shareIntent.putExtra(Intent.EXTRA_TEXT, fullReport);
            startActivity(Intent.createChooser(shareIntent, "Export Attendance Sheet (Excel/CSV)"));
        });

        btnConfirmReport.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirm Attendance Report")
                    .setMessage("Are you sure you want to confirm this report and return to the home screen?")
                    .setPositiveButton("Yes, Confirm", (dialog, which) -> {
                        Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }
}