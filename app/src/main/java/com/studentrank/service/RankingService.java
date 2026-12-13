package com.studentrank.service;

import com.studentrank.model.StudentPerformance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ranks students in descending performance order using Standard Competition Ranking (1, 2, 2, 4).
 * Demonstrates Lab 5 (Generics and Collections.sort).
 */
public class RankingService {

    /**
     * Sorts performances in descending percentage order and assigns competition ranks.
     * Students with no marks receive rank 0 and are placed at the end.
     */
    public List<StudentPerformance> rankStudents(List<StudentPerformance> performances) {
        if (performances == null || performances.isEmpty()) {
            return new ArrayList<>();
        }

        List<StudentPerformance> sorted = new ArrayList<>(performances);
        Collections.sort(sorted);

        long previousScaledPct = Long.MIN_VALUE;
        int currentRank = 0;
        int evaluatedPosition = 0;

        for (StudentPerformance sp : sorted) {
            if (!sp.hasMarks()) {
                sp.setRank(0);
                sp.setTopper(false);
                continue;
            }

            evaluatedPosition++;
            long scaledPct = Math.round(sp.getPercentage() * 10000.0);

            if (evaluatedPosition == 1 || scaledPct != previousScaledPct) {
                currentRank = evaluatedPosition;
                previousScaledPct = scaledPct;
            }

            sp.setRank(currentRank);
            sp.setTopper(currentRank == 1);
        }

        return sorted;
    }

    /**
     * Returns all students holding Rank 1 (handles ties cleanly).
     */
    public List<StudentPerformance> getClassToppers(List<StudentPerformance> rankedPerformances) {
        List<StudentPerformance> toppers = new ArrayList<>();
        if (rankedPerformances == null) {
            return toppers;
        }
        for (StudentPerformance sp : rankedPerformances) {
            if (sp.hasMarks() && sp.getRank() == 1) {
                toppers.add(sp);
            }
        }
        return toppers;
    }

    /**
     * Returns top 3 ranked positions (rank 1..3), naturally preserving tied performers
     * such as 1, 2, 2.
     */
    public List<StudentPerformance> getTopThreePerformers(List<StudentPerformance> rankedPerformances) {
        List<StudentPerformance> topThree = new ArrayList<>();
        if (rankedPerformances == null) {
            return topThree;
        }
        for (StudentPerformance sp : rankedPerformances) {
            if (sp.hasMarks() && sp.getRank() >= 1 && sp.getRank() <= 3) {
                topThree.add(sp);
            }
        }
        return topThree;
    }
}
