package com.studentrank.service;

import com.studentrank.model.GradingRule;

import java.util.List;

/**
 * Strategy interface for configurable academic grading rules.
 * Demonstrates Lab 3 (Interfaces and Dynamic Polymorphism).
 */
public interface GradingStrategy {
    String assignGrade(double percentage, boolean passedAllSubjects);

    List<GradingRule> getRules();

    String getStrategyDescription();
}
