package com.studentrank.model;

/**
 * Aggregated analytics for one subject across all evaluated students.
 */
public class SubjectStats {
    private final Subject subject;
    private final int studentCount;
    private final double averageMarks;
    private final double averagePercentage;
    private final int highestMarks;
    private final int lowestMarks;
    private final int passCount;

    public SubjectStats(Subject subject, int studentCount, double averageMarks,
                        double averagePercentage, int highestMarks,
                        int lowestMarks, int passCount) {
        this.subject = subject;
        this.studentCount = studentCount;
        this.averageMarks = averageMarks;
        this.averagePercentage = averagePercentage;
        this.highestMarks = highestMarks;
        this.lowestMarks = lowestMarks;
        this.passCount = passCount;
    }

    public Subject getSubject() {
        return subject;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public double getAverageMarks() {
        return averageMarks;
    }

    public double getAveragePercentage() {
        return averagePercentage;
    }

    public int getHighestMarks() {
        return highestMarks;
    }

    public int getLowestMarks() {
        return lowestMarks;
    }

    public int getPassCount() {
        return passCount;
    }

    public double getPassRate() {
        return studentCount > 0 ? (passCount * 100.0) / studentCount : 0.0;
    }
}
