package com.studentrank.report;

import com.studentrank.model.MarksEntry;
import com.studentrank.model.Student;
import com.studentrank.model.StudentPerformance;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Renders structured student information and performance reports as HTML using
 * PrintWriter/StringWriter, mirroring Lab 12 (Servlet-based Student Information
 * Web Application) in an Android-native offline WebView/Print-compatible component.
 */
public class StudentHtmlReportRenderer {

    /**
     * Generates an HTML document for a student's profile and marks report card.
     */
    public String renderStudentReportHtml(StudentPerformance sp) {
        StringWriter buffer = new StringWriter();
        PrintWriter out = new PrintWriter(buffer);

        Student student = sp.getStudent();
        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset='UTF-8'>");
        out.println("<style>");
        out.println("body{font-family:sans-serif;margin:16px;color:#1E293B;background:#F8FAFC;}");
        out.println(".card{background:#FFFFFF;border-radius:12px;padding:16px;border:1px solid #E2E8F0;}");
        out.println("h2{margin:0 0 8px 0;color:#0F172A;font-size:18px;}");
        out.println(".meta{font-size:13px;color:#475569;margin-bottom:12px;line-height:1.5;}");
        out.println("table{width:100%;border-collapse:collapse;margin-top:8px;font-size:13px;}");
        out.println("th,td{padding:8px;border-bottom:1px solid #E2E8F0;text-align:left;}");
        out.println("th{background:#F1F5F9;color:#334155;}");
        out.println(".badge{display:inline-block;padding:4px 10px;border-radius:999px;font-weight:bold;font-size:12px;}");
        out.println(".pass{background:#DCFCE7;color:#166534;} .fail{background:#FEE2E2;color:#991B1B;}");
        out.println("</style></head><body>");
        out.println("<div class='card'>");
        out.println("<h2>Student Performance Report Card</h2>");
        out.println("<div class='meta'>");
        out.println("<strong>Name:</strong> " + escapeHtml(student.getName()) + "<br>");
        out.println("<strong>Student ID:</strong> " + escapeHtml(student.getStudentId())
                + " &nbsp;|&nbsp; <strong>USN:</strong> " + escapeHtml(student.getUsn()) + "<br>");
        out.println("<strong>Class:</strong> " + escapeHtml(student.getClassName())
                + " &nbsp;|&nbsp; <strong>Department:</strong> " + escapeHtml(student.getDepartment())
                + " &nbsp;|&nbsp; <strong>Semester:</strong> " + student.getSemester());
        out.println("</div>");

        if (sp.hasMarks()) {
            out.println("<table><tr><th>Code</th><th>Subject</th><th>Marks</th><th>Max</th><th>Status</th></tr>");
            for (MarksEntry entry : sp.getMarksEntries()) {
                String rowStatus = entry.isSubjectPassed() ? "PASS" : "FAIL";
                out.println("<tr><td>" + escapeHtml(entry.getSubjectCode()) + "</td>"
                        + "<td>" + escapeHtml(entry.getSubjectName()) + "</td>"
                        + "<td>" + entry.getMarksObtained() + "</td>"
                        + "<td>" + entry.getMaxMarks() + "</td>"
                        + "<td>" + rowStatus + "</td></tr>");
            }
            out.println("</table>");
            String badgeClass = sp.isPassed() ? "pass" : "fail";
            out.println("<p style='margin-top:14px;font-size:14px;'>");
            out.println("<strong>Total:</strong> " + sp.getTotalObtained() + " / " + sp.getTotalMaxMarks()
                    + " &nbsp;|&nbsp; <strong>Percentage:</strong> " + String.format("%.2f%%", sp.getPercentage())
                    + " &nbsp;|&nbsp; <strong>Grade:</strong> " + escapeHtml(sp.getGrade())
                    + " &nbsp;|&nbsp; <strong>Rank:</strong> "
                    + (sp.getRank() > 0 ? "#" + sp.getRank() : "-") + "</p>");
            out.println("<span class='badge " + badgeClass + "'>" + sp.getStatusText() + "</span>");
        } else {
            out.println("<p>No subject marks recorded for this student yet.</p>");
        }

        out.println("</div></body></html>");
        out.flush();
        return buffer.toString();
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
