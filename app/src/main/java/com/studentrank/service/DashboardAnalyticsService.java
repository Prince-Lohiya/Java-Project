package com.studentrank.service;

import com.studentrank.model.ClassStatistics;
import com.studentrank.model.MarksEntry;
import com.studentrank.model.StudentPerformance;
import com.studentrank.model.Subject;
import com.studentrank.model.SubjectStats;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

/**
 * Computes class-wide and subject-wise academic statistics using Java Streams API.
 * Demonstrates Lab 7 (Streams API - Student Performance Analysis:
 * mapToDouble, average, filter, max, min, Optional, Collectors).
 */
public class DashboardAnalyticsService {
    private final RankingService rankingService;

    public DashboardAnalyticsService() {
        this(new RankingService());
    }

    public DashboardAnalyticsService(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    public ClassStatistics computeStatistics(List<StudentPerformance> performances,
                                             List<Subject> subjects,
                                             List<MarksEntry> allMarks) {
        List<StudentPerformance> ranked = rankingService.rankStudents(performances);
        List<StudentPerformance> evaluated = ranked.stream()
                .filter(StudentPerformance::hasMarks)
                .collect(Collectors.toList());

        OptionalDouble avgOpt = evaluated.stream()
                .mapToDouble(StudentPerformance::getPercentage)
                .average();
        double classAverage = avgOpt.orElse(0.0);

        double highest = evaluated.stream()
                .max(Comparator.comparingDouble(StudentPerformance::getPercentage))
                .map(StudentPerformance::getPercentage)
                .orElse(0.0);

        double lowest = evaluated.stream()
                .min(Comparator.comparingDouble(StudentPerformance::getPercentage))
                .map(StudentPerformance::getPercentage)
                .orElse(0.0);

        int passCount = (int) evaluated.stream()
                .filter(StudentPerformance::isPassed)
                .count();
        int failCount = evaluated.size() - passCount;

        List<StudentPerformance> aboveAverage = evaluated.stream()
                .filter(sp -> sp.getPercentage() > classAverage)
                .collect(Collectors.toList());

        List<StudentPerformance> atRisk = evaluated.stream()
                .filter(sp -> !sp.isPassed())
                .collect(Collectors.toList());

        List<StudentPerformance> toppers = rankingService.getClassToppers(ranked);
        List<StudentPerformance> topThree = rankingService.getTopThreePerformers(ranked);

        Map<String, Long> gradeDistribution = buildGradeDistribution(evaluated);
        List<SubjectStats> subjectStatsList = computeSubjectStats(subjects, allMarks);

        return new ClassStatistics(
                ranked.size(),
                evaluated.size(),
                classAverage,
                highest,
                lowest,
                passCount,
                failCount,
                ranked,
                toppers,
                topThree,
                aboveAverage,
                atRisk,
                subjectStatsList,
                gradeDistribution
        );
    }

    private Map<String, Long> buildGradeDistribution(List<StudentPerformance> evaluated) {
        Map<String, Long> ordered = new LinkedHashMap<>();
        String[] gradeOrder = {"O", "A+", "A", "B+", "B", "C", "F"};
        Map<String, Long> counts = evaluated.stream()
                .collect(Collectors.groupingBy(StudentPerformance::getGrade, Collectors.counting()));
        for (String grade : gradeOrder) {
            ordered.put(grade, counts.getOrDefault(grade, 0L));
        }
        return ordered;
    }

    public List<SubjectStats> computeSubjectStats(List<Subject> subjects, List<MarksEntry> allMarks) {
        List<SubjectStats> stats = new ArrayList<>();
        if (subjects == null || subjects.isEmpty()) {
            return stats;
        }
        List<MarksEntry> safeMarks = allMarks != null ? allMarks : new ArrayList<>();

        for (Subject subject : subjects) {
            List<MarksEntry> subjectEntries = safeMarks.stream()
                    .filter(m -> m.getSubjectDbId() == subject.getDbId())
                    .collect(Collectors.toList());

            int count = subjectEntries.size();
            if (count == 0) {
                stats.add(new SubjectStats(subject, 0, 0.0, 0.0, 0, 0, 0));
                continue;
            }

            double avgMarks = subjectEntries.stream()
                    .mapToInt(MarksEntry::getMarksObtained)
                    .average()
                    .orElse(0.0);

            double avgPct = subjectEntries.stream()
                    .mapToDouble(MarksEntry::getSubjectPercentage)
                    .average()
                    .orElse(0.0);

            int highest = subjectEntries.stream()
                    .mapToInt(MarksEntry::getMarksObtained)
                    .max()
                    .orElse(0);

            int lowest = subjectEntries.stream()
                    .mapToInt(MarksEntry::getMarksObtained)
                    .min()
                    .orElse(0);

            int passCount = (int) subjectEntries.stream()
                    .filter(MarksEntry::isSubjectPassed)
                    .count();

            stats.add(new SubjectStats(subject, count, avgMarks, avgPct, highest, lowest, passCount));
        }

        return stats;
    }
}
