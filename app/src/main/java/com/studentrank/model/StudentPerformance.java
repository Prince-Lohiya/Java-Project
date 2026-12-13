package com.studentrank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregated academic performance for a single student.
 * Implements Comparable for deterministic descending performance ordering (Lab 5).
 */
public class StudentPerformance implements Comparable<StudentPerformance> {
    private final Student student;
    private final List<MarksEntry> marksEntries;
    private final int totalObtained;
    private final int totalMaxMarks;
    private final double percentage;
    private final String grade;
    private final boolean passed;
    private final int failedSubjectsCount;
    private int rank;
    private boolean topper;

    public StudentPerformance(Student student, List<MarksEntry> marksEntries,
                              int totalObtained, int totalMaxMarks,
                              double percentage, String grade,
                              boolean passed, int failedSubjectsCount) {
        this.student = student;
        this.marksEntries = marksEntries != null
                ? new ArrayList<>(marksEntries)
                : new ArrayList<>();
        this.totalObtained = totalObtained;
        this.totalMaxMarks = totalMaxMarks;
        this.percentage = percentage;
        this.grade = grade;
        this.passed = passed;
        this.failedSubjectsCount = failedSubjectsCount;
    }

    public Student getStudent() {
        return student;
    }

    public List<MarksEntry> getMarksEntries() {
        return Collections.unmodifiableList(marksEntries);
    }

    public int getTotalObtained() {
        return totalObtained;
    }

    public int getTotalMaxMarks() {
        return totalMaxMarks;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getGrade() {
        return grade;
    }

    public boolean isPassed() {
        return passed;
    }

    public boolean hasMarks() {
        return totalMaxMarks > 0 && !marksEntries.isEmpty();
    }

    public int getFailedSubjectsCount() {
        return failedSubjectsCount;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public boolean isTopper() {
        return topper;
    }

    public void setTopper(boolean topper) {
        this.topper = topper;
    }

    public String getStatusText() {
        if (!hasMarks()) {
            return "NO MARKS";
        }
        return passed ? "PASS" : "FAIL";
    }

    /**
     * Sorts evaluated students before non-evaluated students, then by percentage descending,
     * total marks descending, and student name ascending.
     */
    @Override
    public int compareTo(StudentPerformance other) {
        int hasMarksCmp = Boolean.compare(other.hasMarks(), this.hasMarks());
        if (hasMarksCmp != 0) {
            return hasMarksCmp;
        }
        long thisScaled = Math.round(this.percentage * 10000.0);
        long otherScaled = Math.round(other.percentage * 10000.0);
        int pctCmp = Long.compare(otherScaled, thisScaled);
        if (pctCmp != 0) {
            return pctCmp;
        }
        int totalCmp = Integer.compare(other.totalObtained, this.totalObtained);
        if (totalCmp != 0) {
            return totalCmp;
        }
        return this.student.getName().compareToIgnoreCase(other.student.getName());
    }
}
