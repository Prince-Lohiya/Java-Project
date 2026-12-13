package com.studentrank.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.studentrank.R;
import com.studentrank.adapter.StudentAdapter;
import com.studentrank.db.StudentRepository;
import com.studentrank.model.ClassStatistics;
import com.studentrank.model.Student;
import com.studentrank.model.StudentPerformance;
import com.studentrank.service.PerformanceFilterService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Displays all students with live search filtering and actions for marks, edit, delete, and details.
 */
public class StudentListActivity extends AppCompatActivity implements StudentAdapter.OnStudentActionListener {

    private StudentRepository repository;
    private final PerformanceFilterService filterService = new PerformanceFilterService();
    private StudentAdapter adapter;
    private TextView tvEmpty;
    private TextInputEditText etSearch;
    private List<StudentPerformance> allPerformances = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        repository = StudentRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarStudents);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvEmpty = findViewById(R.id.tvEmptyStudents);
        etSearch = findViewById(R.id.etSearchStudent);
        RecyclerView rv = findViewById(R.id.rvStudents);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter(this);
        rv.setAdapter(adapter);

        findViewById(R.id.fabAddStudent).setOnClickListener(v ->
                startActivity(new Intent(this, AddEditStudentActivity.class)));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                applyFilter(s != null ? s.toString() : "");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void loadStudents() {
        ClassStatistics stats = repository.getClassStatistics();
        allPerformances = stats.getRankedStudents();
        String query = etSearch.getText() != null ? etSearch.getText().toString() : "";
        applyFilter(query);
    }

    private void applyFilter(String query) {
        String q = query.trim().toLowerCase(Locale.US);
        List<StudentPerformance> filtered;
        if (q.isEmpty()) {
            filtered = allPerformances;
        } else {
            filtered = filterService.filter(allPerformances, sp -> {
                Student s = sp.getStudent();
                return s.getName().toLowerCase(Locale.US).contains(q)
                        || s.getUsn().toLowerCase(Locale.US).contains(q)
                        || s.getStudentId().toLowerCase(Locale.US).contains(q)
                        || s.getClassName().toLowerCase(Locale.US).contains(q);
            });
        }
        adapter.submitList(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onStudentClicked(StudentPerformance performance) {
        Intent intent = new Intent(this, StudentDetailActivity.class);
        intent.putExtra(StudentDetailActivity.EXTRA_STUDENT_DB_ID, performance.getStudent().getDbId());
        startActivity(intent);
    }

    @Override
    public void onEnterMarksClicked(Student student) {
        Intent intent = new Intent(this, MarksEntryActivity.class);
        intent.putExtra(MarksEntryActivity.EXTRA_STUDENT_DB_ID, student.getDbId());
        startActivity(intent);
    }

    @Override
    public void onEditClicked(Student student) {
        Intent intent = new Intent(this, AddEditStudentActivity.class);
        intent.putExtra(AddEditStudentActivity.EXTRA_STUDENT_DB_ID, student.getDbId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClicked(Student student) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Delete " + student.getName() + " (" + student.getUsn() + ") and all their marks?")
                .setPositiveButton("Delete", (d, w) -> {
                    repository.deleteStudent(student.getDbId());
                    Toast.makeText(this, "Student deleted", Toast.LENGTH_SHORT).show();
                    loadStudents();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
