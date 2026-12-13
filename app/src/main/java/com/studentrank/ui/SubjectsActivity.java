package com.studentrank.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.studentrank.R;
import com.studentrank.adapter.SubjectAdapter;
import com.studentrank.db.StudentRepository;
import com.studentrank.exception.InvalidMarksException;
import com.studentrank.exception.ValidationException;
import com.studentrank.model.Subject;

import java.util.List;

/**
 * Activity for managing academic subjects (add, edit, delete, set max & pass marks).
 */
public class SubjectsActivity extends AppCompatActivity implements SubjectAdapter.OnSubjectActionListener {

    private StudentRepository repository;
    private SubjectAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);

        repository = StudentRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarSubjects);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvEmpty = findViewById(R.id.tvEmptySubjects);
        RecyclerView rv = findViewById(R.id.rvSubjects);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectAdapter(this);
        rv.setAdapter(adapter);

        findViewById(R.id.fabAddSubject).setOnClickListener(v -> showSubjectDialog(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects();
    }

    private void loadSubjects() {
        List<Subject> list = repository.getAllSubjects();
        adapter.submitList(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showSubjectDialog(Subject existing) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);

        EditText etCode = new EditText(this);
        etCode.setHint("Subject Code (e.g. 1BAIL306)");
        container.addView(etCode);

        EditText etName = new EditText(this);
        etName.setHint("Subject Name (e.g. OOPs with Java)");
        container.addView(etName);

        EditText etMax = new EditText(this);
        etMax.setHint("Max Marks (e.g. 100)");
        etMax.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        container.addView(etMax);

        EditText etPass = new EditText(this);
        etPass.setHint("Passing Marks (e.g. 40)");
        etPass.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        container.addView(etPass);

        if (existing != null) {
            etCode.setText(existing.getCode());
            etName.setText(existing.getName());
            etMax.setText(String.valueOf(existing.getMaxMarks()));
            etPass.setText(String.valueOf(existing.getPassMarks()));
        } else {
            etMax.setText("100");
            etPass.setText("40");
        }

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Subject" : "Edit Subject")
                .setView(container)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        String code = etCode.getText().toString().trim();
                        String name = etName.getText().toString().trim();
                        int max = Integer.parseInt(etMax.getText().toString().trim());
                        int pass = Integer.parseInt(etPass.getText().toString().trim());

                        if (existing == null) {
                            repository.addSubject(new Subject(code, name, max, pass));
                            Toast.makeText(this, "Subject added", Toast.LENGTH_SHORT).show();
                        } else {
                            repository.updateSubject(new Subject(existing.getDbId(), code, name, max, pass));
                            Toast.makeText(this, "Subject updated", Toast.LENGTH_SHORT).show();
                        }
                        loadSubjects();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Please enter valid numbers for marks", Toast.LENGTH_LONG).show();
                    } catch (ValidationException | InvalidMarksException e) {
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEditSubject(Subject subject) {
        showSubjectDialog(subject);
    }

    @Override
    public void onDeleteSubject(Subject subject) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Subject")
                .setMessage("Delete " + subject.getCode() + " - " + subject.getName()
                        + "? All marks in this subject will also be removed.")
                .setPositiveButton("Delete", (d, w) -> {
                    repository.deleteSubject(subject.getDbId());
                    Toast.makeText(this, "Subject deleted", Toast.LENGTH_SHORT).show();
                    loadSubjects();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
