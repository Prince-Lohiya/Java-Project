package com.studentrank.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.studentrank.R;
import com.studentrank.adapter.RankingAdapter;
import com.studentrank.db.StudentRepository;
import com.studentrank.model.ClassStatistics;
import com.studentrank.model.StudentPerformance;

import java.util.List;
import java.util.Locale;

/**
 * Displays the Class Topper(s) and Top 3 Performers.
 */
public class TopPerformersActivity extends AppCompatActivity {

    private StudentRepository repository;
    private RankingAdapter adapter;
    private TextView tvSummary;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_top_performers);

        repository = StudentRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarTopPerformers);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvSummary = findViewById(R.id.tvTopPerformerSummary);
        tvEmpty = findViewById(R.id.tvEmptyTopPerformers);

        RecyclerView rv = findViewById(R.id.rvTopPerformers);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RankingAdapter(sp -> {
            Intent intent = new Intent(this, StudentDetailActivity.class);
            intent.putExtra(StudentDetailActivity.EXTRA_STUDENT_DB_ID, sp.getStudent().getDbId());
            startActivity(intent);
        });
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ClassStatistics stats = repository.getClassStatistics();
        List<StudentPerformance> topThree = stats.getTopThreePerformers();
        adapter.submitList(topThree);
        tvEmpty.setVisibility(topThree.isEmpty() ? View.VISIBLE : View.GONE);

        if (!stats.getToppers().isEmpty()) {
            StudentPerformance topper = stats.getToppers().get(0);
            tvSummary.setText(String.format(
                    Locale.US,
                    "Class Topper: %s with %.2f%% (Grade %s). Showing %d top performer(s).",
                    topper.getStudent().getName(),
                    topper.getPercentage(),
                    topper.getGrade(),
                    topThree.size()
            ));
        } else {
            tvSummary.setText("Enter student marks to identify the class topper and top 3 performers.");
        }
    }
}
