package com.studentrank.report;

import com.studentrank.model.ClassStatistics;

/**
 * Interface for modular academic report generators.
 * Demonstrates Lab 3 (Packages, Interfaces and Dynamic Polymorphism).
 */
public interface ReportGenerator {
    String getReportTitle();

    String generateReport(ClassStatistics statistics);
}
