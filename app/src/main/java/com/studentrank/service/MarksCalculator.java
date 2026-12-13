package com.studentrank.service;

import com.studentrank.exception.InvalidMarksException;
import com.studentrank.model.MarksEntry;
import com.studentrank.model.Student;
import com.studentrank.model.StudentPerformance;

import java.util.List;

/**
 * Validates marks and calculates totals, percentages, grades, and pass/fail status.
 * Demonstrates Lab 2 (Method Overloading) and Lab 4 (Throwing custom exceptions).
 */
public class MarksCalculator {
    private final GradeCalculator gradeCalculator;
    private final double minOverallPassPercentage;

    public MarksCalculator() {
        this(new GradeCalculator(), 40.0);
    }

    public MarksCalculator(GradeCalculator gradeCalculator, double minOverallPassPercentage) {
        this.gradeCalculator = gradeCalculator;
        this.minOverallPassPercentage = minOverallPassPercentage;
    }

    /**
     * Validates a single mark entry against subject bounds.
     */
    public void validateMarks(int marksObtained, int maxMarks, int passMarks) throws InvalidMarksException {
        if (maxMarks <= 0) {
            throw new InvalidMarksException("Maximum marks must be greater than zero.");
        }
        if (passMarks < 0 || passMarks > maxMarks) {
            throw new InvalidMarksException("Passing marks must be between 0 and " + maxMarks + ".");
        }
        if (marksObtained < 0) {
            throw new InvalidMarksException("Marks cannot be negative (" + marksObtained + ").");
        }
        if (marksObtained > maxMarks) {
            throw new InvalidMarksException(
                    "Marks (" + marksObtained + ") cannot exceed maximum marks (" + maxMarks + ").");
        }
    }

    /**
     * Overload 1: Calculates percentage from raw integer totals.
     */
    public double calculatePercentage(int totalObtained, int totalMaxMarks) {
        if (totalMaxMarks <= 0) {
            return 0.0;
        }
        return (totalObtained * 100.0) / totalMaxMarks;
    }

    /**
     * Overload 2: Calculates percentage directly from a list of MarksEntry items.
     */
    public double calculatePercentage(List<MarksEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return 0.0;
        }
        int obtained = 0;
        int max = 0;
        for (MarksEntry entry : entries) {
            obtained += entry.getMarksObtained();
            max += entry.getMaxMarks();
        }
        return calculatePercentage(obtained, max);
    }

    /**
     * Computes full performance metrics for a student given their marks entries.
     */
    public StudentPerformance evaluateStudent(Student student, List<MarksEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return new StudentPerformance(student, entries, 0, 0, 0.0, "N/A", false, 0);
        }

        int totalObtained = 0;
        int totalMax = 0;
        int failedSubjects = 0;

        for (MarksEntry entry : entries) {
            totalObtained += entry.getMarksObtained();
            totalMax += entry.getMaxMarks();
            if (!entry.isSubjectPassed()) {
                failedSubjects++;
            }
        }

        double percentage = calculatePercentage(totalObtained, totalMax);
        boolean allSubjectsPassed = (failedSubjects == 0);
        boolean overallPassed = allSubjectsPassed && percentage >= minOverallPassPercentage;
        String grade = totalMax > 0
                ? gradeCalculator.calculateGrade(percentage, overallPassed)
                : "N/A";

        return new StudentPerformance(
                student,
                entries,
                totalObtained,
                totalMax,
                percentage,
                grade,
                overallPassed,
                failedSubjects
        );
    }

    public GradeCalculator getGradeCalculator() {
        return gradeCalculator;
    }
}
