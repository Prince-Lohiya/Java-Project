package com.studentrank.ui;

import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.studentrank.R;
import com.studentrank.db.StudentRepository;
import com.studentrank.model.Student;
import com.studentrank.model.StudentPerformance;
import com.studentrank.report.StudentHtmlReportRenderer;

import java.util.Locale;

/**
 * Displays an individual student's complete performance breakdown and rendered HTML report card.
 */
public class StudentDetailActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT_DB_ID = "extra_student_db_id";

    private StudentRepository repository;
    private long studentDbId;
    private TextView tvName;
    private TextView tvMeta;
    private TextView tvMetrics;
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        repository = StudentRepository.getInstance(this);
        studentDbId = getIntent().getLongExtra(EXTRA_STUDENT_DB_ID, -1L);

        MaterialToolbar toolbar = findViewById(R.id.toolbarStudentDetail);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvName = findViewById(R.id.tvDetailName);
        tvMeta = findViewById(R.id.tvDetailMeta);
        tvMetrics = findViewById(R.id.tvDetailMetrics);
        webView = findViewById(R.id.webViewStudentReport);

        findViewById(R.id.btnDetailEditMarks).setOnClickListener(v -> {
            Intent intent = new Intent(this, MarksEntryActivity.class);
            intent.putExtra(MarksEntryActivity.EXTRA_STUDENT_DB_ID, studentDbId);
            startActivity(intent);
        });

        findViewById(R.id.btnDetailEditProfile).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditStudentActivity.class);
            intent.putExtra(AddEditStudentActivity.EXTRA_STUDENT_DB_ID, studentDbId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        StudentPerformance sp = repository.getStudentPerformance(studentDbId);
        if (sp == null) {
            Toast.makeText(this, "Student record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Student s = sp.getStudent();
        tvName.setText(s.getName());
        tvMeta.setText(s.getSummaryLine());

        if (!sp.hasMarks()) {
            tvMetrics.setText(getString(R.string.no_marks_for_student));
        } else {
            tvMetrics.setText(String.format(
                    Locale.US,
                    "Total: %d / %d  •  Percentage: %.2f%%\nGrade: %s  •  Rank: #%d  •  Status: %s",
                    sp.getTotalObtained(),
                    sp.getTotalMaxMarks(),
                    sp.getPercentage(),
                    sp.getGrade(),
                    sp.getRank(),
                    sp.getStatusText()
            ));
        }

        String html = new StudentHtmlReportRenderer().renderStudentReportHtml(sp);
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
    }
}
