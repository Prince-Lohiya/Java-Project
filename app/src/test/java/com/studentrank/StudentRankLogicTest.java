package com.studentrank;

import com.studentrank.exception.InvalidMarksException;
import com.studentrank.model.ClassStatistics;
import com.studentrank.model.MarksEntry;
import com.studentrank.model.Student;
import com.studentrank.model.StudentPerformance;
import com.studentrank.model.Subject;
import com.studentrank.report.ReportHub;
import com.studentrank.service.AnalyticsPipelineCoordinator;
import com.studentrank.service.DashboardAnalyticsService;
import com.studentrank.service.GradeCalculator;
import com.studentrank.service.MarksCalculator;
import com.studentrank.service.PerformanceFilterService;
import com.studentrank.service.RankingService;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying calculation, grading, competition ranking, streams analytics,
 * functional filtering, 3-thread pipeline, and polymorphic reporting.
 */
public class StudentRankLogicTest {

    @Test(expected = InvalidMarksException.class)
    public void validateMarks_rejectsAboveMax() throws InvalidMarksException {
        MarksCalculator calc = new MarksCalculator();
        calc.validateMarks(105, 100, 40);
    }

    @Test(expected = InvalidMarksException.class)
    public void validateMarks_rejectsNegative() throws InvalidMarksException {
        MarksCalculator calc = new MarksCalculator();
        calc.validateMarks(-1, 100, 40);
    }

    @Test
    public void gradeCalculator_assignsExpectedGrades() {
        GradeCalculator gc = new GradeCalculator();
        assertEquals("O", gc.calculateGrade(95.0, true));
        assertEquals("A+", gc.calculateGrade(85.0, true));
        assertEquals("A", gc.calculateGrade(75.0, true));
        assertEquals("B+", gc.calculateGrade(62.0, true));
        assertEquals("B", gc.calculateGrade(55.0, true));
        assertEquals("C", gc.calculateGrade(42.0, true));
        assertEquals("F", gc.calculateGrade(65.0, false));
    }

    @Test
    public void rankingService_handlesCompetitionRankingTies() {
        MarksCalculator calc = new MarksCalculator();
        RankingService rankingService = new RankingService();

        Student s1 = new Student(1, "S1", "Meena", "U1", "3A", "AIML", 3);
        Student s2 = new Student(2, "S2", "Arun", "U2", "3A", "AIML", 3);
        Student s3 = new Student(3, "S3", "Priya", "U3", "3A", "AIML", 3);
        Student s4 = new Student(4, "S4", "Rahul", "U4", "3A", "AIML", 3);

        StudentPerformance p1 = calc.evaluateStudent(s1, Collections.singletonList(
                new MarksEntry(1, 1, 95, 100, 40)));
        StudentPerformance p2 = calc.evaluateStudent(s2, Collections.singletonList(
                new MarksEntry(2, 1, 88, 100, 40)));
        StudentPerformance p3 = calc.evaluateStudent(s3, Collections.singletonList(
                new MarksEntry(3, 1, 88, 100, 40)));
        StudentPerformance p4 = calc.evaluateStudent(s4, Collections.singletonList(
                new MarksEntry(4, 1, 74, 100, 40)));

        List<StudentPerformance> ranked = rankingService.rankStudents(Arrays.asList(p4, p2, p1, p3));

        assertEquals(1, ranked.get(0).getRank());
        assertTrue(ranked.get(0).isTopper());
        assertEquals(2, ranked.get(1).getRank());
        assertEquals(2, ranked.get(2).getRank());
        assertEquals(4, ranked.get(3).getRank());

        // Top 3 performers includes rank 1, 2, 2 (3 students) and excludes rank 4
        assertEquals(3, rankingService.getTopThreePerformers(ranked).size());
    }

    @Test
    public void analyticsAndPipeline_computeAccurateClassMetrics() throws InterruptedException {
        MarksCalculator calc = new MarksCalculator();
        Subject sub1 = new Subject(1, "CS1", "Java", 100, 40);
        Student s1 = new Student(1, "S1", "Meena", "U1", "3A", "AIML", 3);
        Student s2 = new Student(2, "S2", "Kiran", "U2", "3A", "AIML", 3);

        MarksEntry m1 = new MarksEntry(1, 1, 1, "CS1", "Java", 90, 100, 40);
        MarksEntry m2 = new MarksEntry(2, 2, 1, "CS1", "Java", 30, 100, 40);

        StudentPerformance p1 = calc.evaluateStudent(s1, Collections.singletonList(m1));
        StudentPerformance p2 = calc.evaluateStudent(s2, Collections.singletonList(m2));
        assertTrue(p1.isPassed());
        assertFalse(p2.isPassed());

        DashboardAnalyticsService analytics = new DashboardAnalyticsService();
        ClassStatistics stats = analytics.computeStatistics(
                Arrays.asList(p1, p2),
                Collections.singletonList(sub1),
                Arrays.asList(m1, m2)
        );

        assertEquals(2, stats.getTotalStudents());
        assertEquals(60.0, stats.getClassAveragePercentage(), 0.01);
        assertEquals(90.0, stats.getHighestPercentage(), 0.01);
        assertEquals(30.0, stats.getLowestPercentage(), 0.01);
        assertEquals(1, stats.getPassCount());
        assertEquals(1, stats.getFailCount());

        PerformanceFilterService filterService = new PerformanceFilterService();
        assertEquals(1, filterService.getPassedStudents(stats.getRankedStudents()).size());
        assertEquals(1, filterService.getFailedStudents(stats.getRankedStudents()).size());

        AnalyticsPipelineCoordinator coordinator = new AnalyticsPipelineCoordinator();
        AnalyticsPipelineCoordinator.PipelineSummary summary = coordinator.process(stats.getRankedStudents());
        assertEquals(1, summary.getProcessedPassCount());
        assertEquals(1, summary.getDistinctionCount());
        assertEquals(1, summary.getProcessedAlertCount());

        ReportHub hub = new ReportHub(1L);
        Map<String, String> reports = hub.generateAllReports(stats);
        assertEquals(3, reports.size());
    }
}
