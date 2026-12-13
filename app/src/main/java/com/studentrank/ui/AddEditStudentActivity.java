package com.studentrank.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.studentrank.R;
import com.studentrank.db.StudentRepository;
import com.studentrank.exception.DuplicateStudentException;
import com.studentrank.exception.ValidationException;
import com.studentrank.model.Student;

/**
 * Form Activity for adding or editing a student record with validation and duplicate ID/USN checks.
 */
public class AddEditStudentActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT_DB_ID = "extra_student_db_id";

    private StudentRepository repository;
    private long editingDbId = -1L;

    private TextInputEditText etStudentId;
    private TextInputEditText etName;
    private TextInputEditText etUsn;
    private TextInputEditText etClass;
    private TextInputEditText etDepartment;
    private TextInputEditText etSemester;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_student);

        repository = StudentRepository.getInstance(this);
        editingDbId = getIntent().getLongExtra(EXTRA_STUDENT_DB_ID, -1L);

        MaterialToolbar toolbar = findViewById(R.id.toolbarAddEditStudent);
        toolbar.setNavigationOnClickListener(v -> finish());

        etStudentId = findViewById(R.id.etStudentId);
        etName = findViewById(R.id.etStudentName);
        etUsn = findViewById(R.id.etStudentUsn);
        etClass = findViewById(R.id.etStudentClass);
        etDepartment = findViewById(R.id.etStudentDepartment);
        etSemester = findViewById(R.id.etStudentSemester);

        if (editingDbId > 0) {
            toolbar.setTitle(R.string.edit_student_title);
            Student existing = repository.getStudentById(editingDbId);
            if (existing != null) {
                etStudentId.setText(existing.getStudentId());
                etName.setText(existing.getName());
                etUsn.setText(existing.getUsn());
                etClass.setText(existing.getClassName());
                etDepartment.setText(existing.getDepartment());
                etSemester.setText(String.valueOf(existing.getSemester()));
            }
        } else {
            toolbar.setTitle(R.string.add_student_title);
            etStudentId.setText(repository.generateNextStudentId());
            etDepartment.setText("AIML");
            etSemester.setText("3");
        }

        findViewById(R.id.btnSaveStudent).setOnClickListener(v -> saveStudent());
    }

    private void saveStudent() {
        String studentId = textOf(etStudentId);
        String name = textOf(etName);
        String usn = textOf(etUsn);
        String className = textOf(etClass);
        String dept = textOf(etDepartment);
        String semRaw = textOf(etSemester);

        int semester;
        try {
            semester = Integer.parseInt(semRaw);
        } catch (NumberFormatException e) {
            etSemester.setError("Enter valid semester (1-12)");
            etSemester.requestFocus();
            return;
        }

        try {
            if (editingDbId > 0) {
                Student updated = new Student(editingDbId, studentId, name, usn, className, dept, semester);
                repository.updateStudent(updated);
                Toast.makeText(this, "Student updated", Toast.LENGTH_SHORT).show();
            } else {
                Student created = new Student(studentId, name, usn, className, dept, semester);
                repository.addStudent(created);
                Toast.makeText(this, "Student added", Toast.LENGTH_SHORT).show();
            }
            finish();
        } catch (DuplicateStudentException | ValidationException ex) {
            Toast.makeText(this, ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
