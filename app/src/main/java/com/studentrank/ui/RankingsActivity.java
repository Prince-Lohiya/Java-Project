package com.studentrank.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.studentrank.R;
import com.studentrank.adapter.RankingAdapter;
import com.studentrank.db.StudentRepository;
import com.studentrank.model.ClassStatistics;
import com.studentrank.model.StudentPerformance;
import com.studentrank.service.PerformanceFilterService;

import java.util.List;

/**
 * Displays full class rankings using competition ranking (1, 2, 2, 4) with functional filters.
 */
public class RankingsActivity extends AppCompatActivity {

    private StudentRepository repository;
    private final PerformanceFilterService filterService = new PerformanceFilterService();
    private RankingAdapter adapter;
    private TextView tvEmpty;
    private ChipGroup chipGroup;
    private ClassStatistics latestStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rankings);

        repository = StudentRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarRankings);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvEmpty = findViewById(R.id.tvEmptyRankings);
        chipGroup = findViewById(R.id.chipGroupRankingFilter);

        RecyclerView rv = findViewById(R.id.rvRankings);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RankingAdapter(sp -> {
            Intent intent = new Intent(this, StudentDetailActivity.class);
            intent.putExtra(StudentDetailActivity.EXTRA_STUDENT_DB_ID, sp.getStudent().getDbId());
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> applySelectedFilter());
    }

    @Override
    protected void onResume() {
        super.onResume();
        latestStats = repository.getClassStatistics();
        applySelectedFilter();
    }

    private void applySelectedFilter() {
        if (latestStats == null) {
            return;
        }
        List<StudentPerformance> base = latestStats.getRankedStudents();
        int checkedId = chipGroup.getCheckedChipId();
        List<StudentPerformance> filtered;
        if (checkedId == R.id.chipFilterPass) {
            filtered = filterService.getPassedStudents(base);
        } else if (checkedId == R.id.chipFilterFail) {
            filtered = filterService.getFailedStudents(base);
        } else if (checkedId == R.id.chipFilterDistinction) {
            filtered = filterService.getDistinctionStudents(base);
        } else {
            filtered = base;
        }
        adapter.submitList(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
