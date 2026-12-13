package com.studentrank.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.studentrank.R;
import com.studentrank.adapter.SubjectStatAdapter;
import com.studentrank.db.StudentRepository;
import com.studentrank.model.ClassStatistics;
import com.studentrank.model.SubjectStats;
import com.studentrank.ui.view.SubjectBarChartView;

import java.util.List;

/**
 * Displays subject-wise average, high/low scores, pass rates, and bar chart.
 */
public class SubjectPerformanceActivity extends AppCompatActivity {

    private StudentRepository repository;
    private SubjectStatAdapter adapter;
    private SubjectBarChartView chartView;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_performance);

        repository = StudentRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarSubjectPerf);
        toolbar.setNavigationOnClickListener(v -> finish());

        chartView = findViewById(R.id.chartSubjectPerf);
        tvEmpty = findViewById(R.id.tvEmptySubjectStats);

        RecyclerView rv = findViewById(R.id.rvSubjectStats);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectStatAdapter();
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ClassStatistics stats = repository.getClassStatistics();
        List<SubjectStats> list = stats.getSubjectStatsList();
        chartView.setData(list);
        adapter.submitList(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
