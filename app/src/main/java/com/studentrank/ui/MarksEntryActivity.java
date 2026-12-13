package com.studentrank.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.studentrank.R;
import com.studentrank.adapter.SubjectMarksInputAdapter;
import com.studentrank.db.StudentRepository;
import com.studentrank.exception.InvalidMarksException;
import com.studentrank.exception.ValidationException;
import com.studentrank.model.MarksEntry;
import com.studentrank.model.Student;
import com.studentrank.model.StudentPerformance;
import com.studentrank.model.Subject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Activity for entering, editing, validating, and saving subject marks for a selected student.
 */
public class MarksEntryActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT_DB_ID = "extra_student_db_id";

    private StudentRepository repository;
    private Spinner spinnerStudents;
    private TextView tvCurrentPerformance;
    private TextView tvEmptyState;
    private MaterialButton btnSaveMarks;
    private SubjectMarksInputAdapter adapter;

    private List<Student> students = new ArrayList<>();
    private List<Subject> subjects = new ArrayList<>();
    private long preselectedStudentId = -1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_marks_entry);

        repository = StudentRepository.getInstance(this);
        preselectedStudentId = getIntent().getLongExtra(EXTRA_STUDENT_DB_ID, -1L);

        MaterialToolbar toolbar = findViewById(R.id.toolbarMarksEntry);
        toolbar.setNavigationOnClickListener(v -> finish());

        spinnerStudents = findViewById(R.id.spinnerSelectStudent);
        tvCurrentPerformance = findViewById(R.id.tvCurrentPerformance);
        tvEmptyState = findViewById(R.id.tvMarksEmptyState);
        btnSaveMarks = findViewById(R.id.btnSaveMarks);

        RecyclerView rv = findViewById(R.id.rvMarksSubjects);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectMarksInputAdapter();
        rv.setAdapter(adapter);

        btnSaveMarks.setOnClickListener(v -> saveCurrentStudentMarks());

        loadData();
    }

    private void loadData() {
        students = repository.getAllStudents();
        subjects = repository.getAllSubjects();

        if (students.isEmpty()) {
            tvEmptyState.setText(getString(R.string.no_students_message));
            tvEmptyState.setVisibility(View.VISIBLE);
            btnSaveMarks.setEnabled(false);
            return;
        }
        if (subjects.isEmpty()) {
            tvEmptyState.setText(getString(R.string.no_subjects_message));
            tvEmptyState.setVisibility(View.VISIBLE);
            btnSaveMarks.setEnabled(false);
            return;
        }

        tvEmptyState.setVisibility(View.GONE);
        btnSaveMarks.setEnabled(true);

        List<String> labels = new ArrayList<>();
        int selectedIndex = 0;
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            labels.add(s.getDisplayLabel());
            if (s.getDbId() == preselectedStudentId) {
                selectedIndex = i;
            }
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, labels);
        spinnerStudents.setAdapter(spinnerAdapter);
        spinnerStudents.setSelection(selectedIndex);

        spinnerStudents.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadMarksForSelectedStudent(students.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        loadMarksForSelectedStudent(students.get(selectedIndex));
    }

    private void loadMarksForSelectedStudent(Student student) {
        List<MarksEntry> existing = repository.getMarksForStudent(student.getDbId());
        Map<Long, Integer> marksMap = new HashMap<>();
        for (MarksEntry entry : existing) {
            marksMap.put(entry.getSubjectDbId(), entry.getMarksObtained());
        }
        adapter.setData(subjects, marksMap);
        updatePerformanceBanner(student.getDbId());
    }

    private void updatePerformanceBanner(long studentDbId) {
        StudentPerformance sp = repository.getStudentPerformance(studentDbId);
        if (sp == null || !sp.hasMarks()) {
            tvCurrentPerformance.setText("Current: No marks recorded yet");
        } else {
            tvCurrentPerformance.setText(String.format(
                    Locale.US,
                    "Current: %d/%d (%.2f%%)  •  Grade %s  •  Rank #%d  •  %s",
                    sp.getTotalObtained(),
                    sp.getTotalMaxMarks(),
                    sp.getPercentage(),
                    sp.getGrade(),
                    sp.getRank(),
                    sp.getStatusText()
            ));
        }
    }

    private void saveCurrentStudentMarks() {
        int pos = spinnerStudents.getSelectedItemPosition();
        if (pos < 0 || pos >= students.size()) {
            return;
        }
        Student student = students.get(pos);

        try {
            Map<Long, Integer> collected = adapter.collectValidatedMarks();
            repository.saveStudentMarks(student.getDbId(), collected);
            updatePerformanceBanner(student.getDbId());
            Toast.makeText(this, "Marks saved & rankings updated!", Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException | ValidationException | InvalidMarksException ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
