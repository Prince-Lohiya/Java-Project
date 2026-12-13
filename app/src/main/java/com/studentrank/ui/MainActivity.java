package com.studentrank.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.studentrank.R;
import com.studentrank.db.StudentRepository;
import com.studentrank.model.ClassStatistics;
import com.studentrank.model.StudentPerformance;
import com.studentrank.service.AnalyticsPipelineCoordinator;
import com.studentrank.ui.view.GradeDistributionBarView;
import com.studentrank.ui.view.SubjectBarChartView;

import java.util.List;
import java.util.Locale;

/**
 * Main Dashboard Activity for StudentRank.
 * Displays class KPIs, class topper, top 3 performers, subject-wise average chart,
 * grade distribution chart, and 3-thread analytics pipeline summary.
 */
public class MainActivity extends AppCompatActivity {

    private StudentRepository repository;
    private TextView tvTopperName;
    private TextView tvTopperDetails;
    private TextView tvKpiTotalStudents;
    private TextView tvKpiClassAvg;
    private TextView tvKpiHighest;
    private TextView tvKpiLowest;
    private TextView tvPassFailSummary;
    private TextView tvTopThreePreview;
    private TextView tvPipelineSummary;
    private SubjectBarChartView chartSubjectAvg;
    private GradeDistributionBarView chartGradeDist;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = StudentRepository.getInstance(this);
        seedInitialDataOnce();
        bindViews();
        bindNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void seedInitialDataOnce() {
        try {
            repository.seedSampleDataIfEmpty();
        } catch (Exception e) {
            Toast.makeText(this, "Seed warning: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void bindViews() {
        tvTopperName = findViewById(R.id.tvTopperName);
        tvTopperDetails = findViewById(R.id.tvTopperDetails);
        tvKpiTotalStudents = findViewById(R.id.tvKpiTotalStudents);
        tvKpiClassAvg = findViewById(R.id.tvKpiClassAvg);
        tvKpiHighest = findViewById(R.id.tvKpiHighest);
        tvKpiLowest = findViewById(R.id.tvKpiLowest);
        tvPassFailSummary = findViewById(R.id.tvPassFailSummary);
        tvTopThreePreview = findViewById(R.id.tvTopThreePreview);
        tvPipelineSummary = findViewById(R.id.tvPipelineSummary);
        chartSubjectAvg = findViewById(R.id.chartSubjectAvg);
        chartGradeDist = findViewById(R.id.chartGradeDist);
    }

    private void bindNavigation() {
        findViewById(R.id.btnNavStudents).setOnClickListener(v ->
                startActivity(new Intent(this, StudentListActivity.class)));
        findViewById(R.id.btnNavSubjects).setOnClickListener(v ->
                startActivity(new Intent(this, SubjectsActivity.class)));
        findViewById(R.id.btnNavMarks).setOnClickListener(v ->
                startActivity(new Intent(this, MarksEntryActivity.class)));
        findViewById(R.id.btnNavRankings).setOnClickListener(v ->
                startActivity(new Intent(this, RankingsActivity.class)));
        findViewById(R.id.btnNavTopThree).setOnClickListener(v ->
                startActivity(new Intent(this, TopPerformersActivity.class)));
        findViewById(R.id.btnNavSubjectStats).setOnClickListener(v ->
                startActivity(new Intent(this, SubjectPerformanceActivity.class)));
        findViewById(R.id.btnNavReports).setOnClickListener(v ->
                startActivity(new Intent(this, ReportsActivity.class)));
    }

    private void refreshDashboard() {
        ClassStatistics stats = repository.getClassStatistics();

        tvKpiTotalStudents.setText(String.valueOf(stats.getTotalStudents()));
        tvKpiClassAvg.setText(String.format(Locale.US, "%.1f%%", stats.getClassAveragePercentage()));
        tvKpiHighest.setText(String.format(Locale.US, "%.1f%%", stats.getHighestPercentage()));
        tvKpiLowest.setText(String.format(Locale.US, "%.1f%%", stats.getLowestPercentage()));
        tvPassFailSummary.setText(String.format(Locale.US, "Pass: %d  •  Fail: %d",
                stats.getPassCount(), stats.getFailCount()));

        List<StudentPerformance> toppers = stats.getToppers();
        if (toppers.isEmpty()) {
            tvTopperName.setText("No evaluated students yet");
            tvTopperDetails.setText("Enter student marks to calculate topper and rankings");
        } else if (toppers.size() == 1) {
            StudentPerformance t = toppers.get(0);
            tvTopperName.setText(t.getStudent().getName());
            tvTopperDetails.setText(String.format(Locale.US, "%s  •  %.2f%% (%d/%d)  •  Grade %s",
                    t.getStudent().getUsn(), t.getPercentage(),
                    t.getTotalObtained(), t.getTotalMaxMarks(), t.getGrade()));
        } else {
            StringBuilder names = new StringBuilder();
            for (int i = 0; i < toppers.size(); i++) {
                if (i > 0) names.append(" & ");
                names.append(toppers.get(i).getStudent().getName());
            }
            StudentPerformance first = toppers.get(0);
            tvTopperName.setText("Tied Toppers: " + names);
            tvTopperDetails.setText(String.format(Locale.US, "%.2f%% (%d/%d)  •  Grade %s",
                    first.getPercentage(), first.getTotalObtained(),
                    first.getTotalMaxMarks(), first.getGrade()));
        }

        List<StudentPerformance> topThree = stats.getTopThreePerformers();
        if (topThree.isEmpty()) {
            tvTopThreePreview.setText(getString(R.string.no_toppers_message));
        } else {
            StringBuilder sb = new StringBuilder();
            for (StudentPerformance sp : topThree) {
                sb.append(String.format(Locale.US, "#%d  %s (%s) — %.2f%% [%s]\n",
                        sp.getRank(), sp.getStudent().getName(), sp.getStudent().getUsn(),
                        sp.getPercentage(), sp.getGrade()));
            }
            tvTopThreePreview.setText(sb.toString().trim());
        }

        chartSubjectAvg.setData(stats.getSubjectStatsList());
        chartGradeDist.setDistribution(stats.getGradeDistribution());

        runThreeThreadPipeline(stats.getRankedStudents());
    }

    private void runThreeThreadPipeline(List<StudentPerformance> ranked) {
        new Thread(() -> {
            try {
                AnalyticsPipelineCoordinator coordinator = new AnalyticsPipelineCoordinator();
                AnalyticsPipelineCoordinator.PipelineSummary summary = coordinator.process(ranked);
                runOnUiThread(() -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append(String.format(Locale.US,
                            "Passed: %d (Distinction >=75%%: %d)  •  Alerts: %d",
                            summary.getProcessedPassCount(),
                            summary.getDistinctionCount(),
                            summary.getProcessedAlertCount()));
                    for (String alert : summary.getAlerts()) {
                        sb.append("\n• ").append(alert);
                    }
                    tvPipelineSummary.setText(sb.toString());
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "SR-DashboardPipelineRunner").start();
    }
}
