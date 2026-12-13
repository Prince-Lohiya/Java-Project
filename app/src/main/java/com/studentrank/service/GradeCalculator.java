package com.studentrank.service;

import com.studentrank.model.GradingRule;

import java.util.List;

/**
 * Calculates student grades using a configurable GradingStrategy.
 * Demonstrates Lab 2 (Method Overloading) and Lab 3 (Interface Delegation).
 */
public class GradeCalculator {
    private GradingStrategy strategy;

    public GradeCalculator() {
        this(new ConfigurableGradingStrategy());
    }

    public GradeCalculator(GradingStrategy strategy) {
        this.strategy = strategy != null ? strategy : new ConfigurableGradingStrategy();
    }

    public void setStrategy(GradingStrategy strategy) {
        if (strategy != null) {
            this.strategy = strategy;
        }
    }

    public GradingStrategy getStrategy() {
        return strategy;
    }

    /**
     * Overload 1: Assigns grade from percentage assuming all subjects passed.
     */
    public String calculateGrade(double percentage) {
        return calculateGrade(percentage, true);
    }

    /**
     * Overload 2: Assigns grade taking per-subject pass flag into account.
     */
    public String calculateGrade(double percentage, boolean allSubjectsPassed) {
        return strategy.assignGrade(percentage, allSubjectsPassed);
    }

    /**
     * Overload 3: Assigns grade directly from obtained and maximum marks.
     */
    public String calculateGrade(int obtainedMarks, int maxMarks, boolean allSubjectsPassed) {
        if (maxMarks <= 0) {
            return "N/A";
        }
        double percentage = (obtainedMarks * 100.0) / maxMarks;
        return calculateGrade(percentage, allSubjectsPassed);
    }

    public List<GradingRule> getGradingRules() {
        return strategy.getRules();
    }
}
