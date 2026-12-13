package com.studentrank.report;

import com.studentrank.model.ClassStatistics;
import com.studentrank.model.StudentPerformance;

/**
 * Generates the full class ranking report with competition ranks (1, 2, 2, 4).
 * Demonstrates Lab 3 (Interface implementation & Dynamic Polymorphism).
 */
public class ClassRankingReport implements ReportGenerator {

    @Override
    public String getReportTitle() {
        return "Class Ranking Report";
    }

    @Override
    public String generateReport(ClassStatistics statistics) {
        if (statistics == null || statistics.getRankedStudents().isEmpty()) {
            return "No students available for class ranking.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("CLASS RANKING REPORT (COMPETITION RANKING)\n");
        sb.append("===========================================\n");
        sb.append(String.format("Total Students: %d | Evaluated: %d | Class Avg: %.2f%%%n",
                statistics.getTotalStudents(),
                statistics.getEvaluatedStudents(),
                statistics.getClassAveragePercentage()));
        sb.append(String.format("Highest: %.2f%% | Lowest: %.2f%% | Pass: %d | Fail: %d%n",
                statistics.getHighestPercentage(),
                statistics.getLowestPercentage(),
                statistics.getPassCount(),
                statistics.getFailCount()));
        sb.append("-------------------------------------------\n");
        sb.append(String.format("%-5s %-16s %-12s %7s %-5s %-5s%n",
                "Rank", "Name", "USN", "Pct", "Grade", "Stat"));
        sb.append("-------------------------------------------\n");

        for (StudentPerformance sp : statistics.getRankedStudents()) {
            String rankStr = sp.getRank() > 0 ? "#" + sp.getRank() : "-";
            String name = sp.getStudent().getName();
            if (name.length() > 16) {
                name = name.substring(0, 13) + "...";
            }
            sb.append(String.format("%-5s %-16s %-12s %6.2f%% %-5s %-5s%n",
                    rankStr,
                    name,
                    sp.getStudent().getUsn(),
                    sp.getPercentage(),
                    sp.getGrade(),
                    sp.getStatusText()));
        }
        return sb.toString();
    }
}
