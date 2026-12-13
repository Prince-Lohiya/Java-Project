package com.studentrank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Snapshot of class-wide academic analytics for Dashboard and Reports.
 */
public class ClassStatistics {
    private final int totalStudents;
    private final int evaluatedStudents;
    private final double classAveragePercentage;
    private final double highestPercentage;
    private final double lowestPercentage;
    private final int passCount;
    private final int failCount;
    private final List<StudentPerformance> rankedStudents;
    private final List<StudentPerformance> toppers;
    private final List<StudentPerformance> topThreePerformers;
    private final List<StudentPerformance> aboveAveragePerformers;
    private final List<StudentPerformance> atRiskStudents;
    private final List<SubjectStats> subjectStatsList;
    private final Map<String, Long> gradeDistribution;

    public ClassStatistics(int totalStudents,
                           int evaluatedStudents,
                           double classAveragePercentage,
                           double highestPercentage,
                           double lowestPercentage,
                           int passCount,
                           int failCount,
                           List<StudentPerformance> rankedStudents,
                           List<StudentPerformance> toppers,
                           List<StudentPerformance> topThreePerformers,
                           List<StudentPerformance> aboveAveragePerformers,
                           List<StudentPerformance> atRiskStudents,
                           List<SubjectStats> subjectStatsList,
                           Map<String, Long> gradeDistribution) {
        this.totalStudents = totalStudents;
        this.evaluatedStudents = evaluatedStudents;
        this.classAveragePercentage = classAveragePercentage;
        this.highestPercentage = highestPercentage;
        this.lowestPercentage = lowestPercentage;
        this.passCount = passCount;
        this.failCount = failCount;
        this.rankedStudents = rankedStudents != null ? new ArrayList<>(rankedStudents) : new ArrayList<>();
        this.toppers = toppers != null ? new ArrayList<>(toppers) : new ArrayList<>();
        this.topThreePerformers = topThreePerformers != null ? new ArrayList<>(topThreePerformers) : new ArrayList<>();
        this.aboveAveragePerformers = aboveAveragePerformers != null ? new ArrayList<>(aboveAveragePerformers) : new ArrayList<>();
        this.atRiskStudents = atRiskStudents != null ? new ArrayList<>(atRiskStudents) : new ArrayList<>();
        this.subjectStatsList = subjectStatsList != null ? new ArrayList<>(subjectStatsList) : new ArrayList<>();
        this.gradeDistribution = gradeDistribution != null ? new LinkedHashMap<>(gradeDistribution) : new LinkedHashMap<>();
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public int getEvaluatedStudents() {
        return evaluatedStudents;
    }

    public double getClassAveragePercentage() {
        return classAveragePercentage;
    }

    public double getHighestPercentage() {
        return highestPercentage;
    }

    public double getLowestPercentage() {
        return lowestPercentage;
    }

    public int getPassCount() {
        return passCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public List<StudentPerformance> getRankedStudents() {
        return Collections.unmodifiableList(rankedStudents);
    }

    public List<StudentPerformance> getToppers() {
        return Collections.unmodifiableList(toppers);
    }

    public List<StudentPerformance> getTopThreePerformers() {
        return Collections.unmodifiableList(topThreePerformers);
    }

    public List<StudentPerformance> getAboveAveragePerformers() {
        return Collections.unmodifiableList(aboveAveragePerformers);
    }

    public List<StudentPerformance> getAtRiskStudents() {
        return Collections.unmodifiableList(atRiskStudents);
    }

    public List<SubjectStats> getSubjectStatsList() {
        return Collections.unmodifiableList(subjectStatsList);
    }

    public Map<String, Long> getGradeDistribution() {
        return Collections.unmodifiableMap(gradeDistribution);
    }
}
