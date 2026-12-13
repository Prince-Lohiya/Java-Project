package com.studentrank.report;

import com.studentrank.model.ClassStatistics;
import com.studentrank.model.SubjectStats;

/**
 * Generates a subject-wise academic performance breakdown report.
 * Demonstrates Lab 3 (Interface implementation & Dynamic Polymorphism).
 */
public class SubjectPerformanceReport implements ReportGenerator {

    @Override
    public String getReportTitle() {
        return "Subject-wise Performance Report";
    }

    @Override
    public String generateReport(ClassStatistics statistics) {
        if (statistics == null || statistics.getSubjectStatsList().isEmpty()) {
            return "No subjects configured yet.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("SUBJECT-WISE PERFORMANCE REPORT\n");
        sb.append("===========================================\n");
        sb.append(String.format("%-8s %-16s %6s %6s %5s %5s %6s%n",
                "Code", "Subject", "Avg", "Avg%", "High", "Low", "Pass%"));
        sb.append("-------------------------------------------\n");

        for (SubjectStats s : statistics.getSubjectStatsList()) {
            String name = s.getSubject().getName();
            if (name.length() > 16) {
                name = name.substring(0, 13) + "...";
            }
            sb.append(String.format("%-8s %-16s %6.1f %5.1f%% %5d %5d %5.1f%%%n",
                    s.getSubject().getCode(),
                    name,
                    s.getAverageMarks(),
                    s.getAveragePercentage(),
                    s.getHighestMarks(),
                    s.getLowestMarks(),
                    s.getPassRate()));
        }
        return sb.toString();
    }
}
