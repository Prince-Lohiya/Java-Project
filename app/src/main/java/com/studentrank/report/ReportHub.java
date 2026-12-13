package com.studentrank.report;

import com.studentrank.model.ClassStatistics;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Coordinates multiple ReportGenerator implementations behind a single interface array
 * using dynamic polymorphism (Lab 3).
 */
public class ReportHub {
    private final ReportGenerator[] generators;

    public ReportHub(long selectedStudentDbId) {
        this.generators = new ReportGenerator[]{
                new ClassRankingReport(),
                new SubjectPerformanceReport(),
                new IndividualStudentReport(selectedStudentDbId)
        };
    }

    public ReportGenerator[] getGenerators() {
        return generators;
    }

    /**
     * Dispatches generateReport() polymorphically across every registered generator.
     */
    public Map<String, String> generateAllReports(ClassStatistics statistics) {
        Map<String, String> output = new LinkedHashMap<>();
        for (ReportGenerator generator : generators) {
            output.put(generator.getReportTitle(), generator.generateReport(statistics));
        }
        return output;
    }
}
