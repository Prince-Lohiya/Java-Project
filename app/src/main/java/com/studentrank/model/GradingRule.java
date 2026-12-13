package com.studentrank.model;

/**
 * Configurable grading threshold rule.
 * Demonstrates Lab 1 constructor chaining via this(...).
 */
public class GradingRule {
    private final String grade;
    private final double minPercentage;
    private final String description;

    public GradingRule(String grade, double minPercentage) {
        this(grade, minPercentage, "");
    }

    public GradingRule(String grade, double minPercentage, String description) {
        this.grade = grade;
        this.minPercentage = minPercentage;
        this.description = description != null ? description : "";
    }

    public String getGrade() {
        return grade;
    }

    public double getMinPercentage() {
        return minPercentage;
    }

    public String getDescription() {
        return description;
    }
}
