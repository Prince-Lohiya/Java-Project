package com.studentrank.report;

import com.studentrank.model.ClassStatistics;
import com.studentrank.model.MarksEntry;
import com.studentrank.model.StudentPerformance;

/**
 * Generates an individual student performance report.
 * Demonstrates Lab 3 (Interface implementation & Dynamic Polymorphism).
 */
public class IndividualStudentReport implements ReportGenerator {
    private final long targetStudentDbId;

    public IndividualStudentReport() {
        this(-1L);
    }

    public IndividualStudentReport(long targetStudentDbId) {
        this.targetStudentDbId = targetStudentDbId;
    }

    @Override
    public String getReportTitle() {
        return "Individual Student Performance Report";
    }

    @Override
    public String generateReport(ClassStatistics statistics) {
        if (statistics == null || statistics.getRankedStudents().isEmpty()) {
            return "No student records available to generate an individual report.";
        }

        StudentPerformance target = null;
        if (targetStudentDbId > 0) {
            for (StudentPerformance sp : statistics.getRankedStudents()) {
                if (sp.getStudent().getDbId() == targetStudentDbId) {
                    target = sp;
                    break;
                }
            }
        }
        if (target == null) {
            target = statistics.getRankedStudents().get(0);
        }

        return formatSingleStudent(target);
    }

    public String formatSingleStudent(StudentPerformance sp) {
        StringBuilder sb = new StringBuilder();
        sb.append("STUDENT PERFORMANCE REPORT\n");
        sb.append("========================================\n");
        sb.append("Name      : ").append(sp.getStudent().getName()).append("\n");
        sb.append("Student ID: ").append(sp.getStudent().getStudentId()).append("\n");
        sb.append("USN/Roll  : ").append(sp.getStudent().getUsn()).append("\n");
        sb.append("Class     : ").append(sp.getStudent().getClassName())
                .append(" | Dept: ").append(sp.getStudent().getDepartment())
                .append(" | Sem ").append(sp.getStudent().getSemester()).append("\n");
        sb.append("----------------------------------------\n");

        if (!sp.hasMarks()) {
            sb.append("Marks     : No subject marks entered yet.\n");
            return sb.toString();
        }

        sb.append(String.format("%-10s %-18s %8s %6s%n", "Code", "Subject", "Score", "Status"));
        sb.append("----------------------------------------\n");
        for (MarksEntry entry : sp.getMarksEntries()) {
            String name = entry.getSubjectName();
            if (name.length() > 18) {
                name = name.substring(0, 15) + "...";
            }
            sb.append(String.format("%-10s %-18s %3d/%-4d %6s%n",
                    entry.getSubjectCode(),
                    name,
                    entry.getMarksObtained(),
                    entry.getMaxMarks(),
                    entry.isSubjectPassed() ? "PASS" : "FAIL"));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Total Marks : %d / %d%n", sp.getTotalObtained(), sp.getTotalMaxMarks()));
        sb.append(String.format("Percentage  : %.2f%%%n", sp.getPercentage()));
        sb.append("Grade       : ").append(sp.getGrade()).append("\n");
        sb.append("Rank        : ").append(sp.getRank() > 0 ? "#" + sp.getRank() : "Unranked")
                .append(sp.isTopper() ? " (CLASS TOPPER)" : "").append("\n");
        sb.append("Result      : ").append(sp.getStatusText()).append("\n");
        return sb.toString();
    }
}
