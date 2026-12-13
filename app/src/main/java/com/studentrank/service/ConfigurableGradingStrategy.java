package com.studentrank.service;

import com.studentrank.model.GradingRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Configurable percentage-based grading strategy.
 * Default rules:
 *   O  : >= 90%
 *   A+ : >= 80%
 *   A  : >= 70%
 *   B+ : >= 60%
 *   B  : >= 50%
 *   C  : >= 40%
 *   F  : < 40% or failed any subject
 */
public class ConfigurableGradingStrategy implements GradingStrategy {
    private final List<GradingRule> rules;
    private final double minPassPercentage;

    public ConfigurableGradingStrategy() {
        this(createDefaultRules(), 40.0);
    }

    public ConfigurableGradingStrategy(List<GradingRule> customRules, double minPassPercentage) {
        this.rules = new ArrayList<>(customRules);
        this.rules.sort(Comparator.comparingDouble(GradingRule::getMinPercentage).reversed());
        this.minPassPercentage = minPassPercentage;
    }

    public static List<GradingRule> createDefaultRules() {
        List<GradingRule> defaults = new ArrayList<>();
        defaults.add(new GradingRule("O", 90.0, "Outstanding (90% - 100%)"));
        defaults.add(new GradingRule("A+", 80.0, "Excellent (80% - 89.99%)"));
        defaults.add(new GradingRule("A", 70.0, "Very Good (70% - 79.99%)"));
        defaults.add(new GradingRule("B+", 60.0, "Good (60% - 69.99%)"));
        defaults.add(new GradingRule("B", 50.0, "Above Average (50% - 59.99%)"));
        defaults.add(new GradingRule("C", 40.0, "Pass (40% - 49.99%)"));
        defaults.add(new GradingRule("F", 0.0, "Fail (< 40% or failed any subject)"));
        return defaults;
    }

    @Override
    public String assignGrade(double percentage, boolean passedAllSubjects) {
        if (!passedAllSubjects || percentage < minPassPercentage) {
            return "F";
        }
        for (GradingRule rule : rules) {
            if ("F".equalsIgnoreCase(rule.getGrade())) {
                continue;
            }
            if (percentage >= rule.getMinPercentage()) {
                return rule.getGrade();
            }
        }
        return "F";
    }

    @Override
    public List<GradingRule> getRules() {
        return Collections.unmodifiableList(rules);
    }

    public double getMinPassPercentage() {
        return minPassPercentage;
    }

    @Override
    public String getStrategyDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("Grading Scale (Pass requires >= ")
                .append(String.format("%.0f", minPassPercentage))
                .append("% overall AND passing marks in every subject):\n");
        for (GradingRule rule : rules) {
            sb.append("• ").append(rule.getGrade())
                    .append(" : ").append(rule.getDescription()).append("\n");
        }
        return sb.toString().trim();
    }
}
