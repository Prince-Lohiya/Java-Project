package com.studentrank.service;

import com.studentrank.model.StudentPerformance;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Functional programming utilities for filtering, mapping, and inspecting
 * student performance records.
 * Demonstrates Lab 6 (Lambda expressions, Predicate, Function, Consumer, method references).
 */
public class PerformanceFilterService {

    public List<StudentPerformance> filter(List<StudentPerformance> list,
                                           Predicate<StudentPerformance> predicate) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return list.stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    public <R> List<R> transform(List<StudentPerformance> list,
                                 Function<StudentPerformance, R> mapper) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return list.stream()
                .map(mapper)
                .collect(Collectors.toList());
    }

    public void processEach(List<StudentPerformance> list,
                            Predicate<StudentPerformance> filter,
                            Consumer<StudentPerformance> consumer) {
        if (list == null || list.isEmpty()) {
            return;
        }
        list.stream()
                .filter(filter)
                .forEach(consumer);
    }

    public List<StudentPerformance> getPassedStudents(List<StudentPerformance> list) {
        return filter(list, sp -> sp.hasMarks() && sp.isPassed());
    }

    public List<StudentPerformance> getFailedStudents(List<StudentPerformance> list) {
        return filter(list, sp -> sp.hasMarks() && !sp.isPassed());
    }

    public List<StudentPerformance> getDistinctionStudents(List<StudentPerformance> list) {
        return filter(list, sp -> sp.hasMarks() && sp.isPassed() && sp.getPercentage() >= 75.0);
    }

    public List<String> formatSummaryLines(List<StudentPerformance> list) {
        Function<StudentPerformance, String> formatter = sp -> String.format(
                "#%s %s (%s) - %.2f%% [%s - %s]",
                sp.getRank() > 0 ? String.valueOf(sp.getRank()) : "-",
                sp.getStudent().getName(),
                sp.getStudent().getUsn(),
                sp.getPercentage(),
                sp.getGrade(),
                sp.getStatusText()
        );
        return transform(list, formatter);
    }
}
