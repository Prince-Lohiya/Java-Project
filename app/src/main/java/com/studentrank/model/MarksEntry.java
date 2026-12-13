package com.studentrank.model;

/**
 * Represents a student's scored marks in one subject.
 * Demonstrates Lab 1 constructor chaining via this(...).
 */
public class MarksEntry {
    private long dbId;
    private long studentDbId;
    private long subjectDbId;
    private String subjectCode;
    private String subjectName;
    private int marksObtained;
    private int maxMarks;
    private int passMarks;

    public MarksEntry(long studentDbId, long subjectDbId, int marksObtained, int maxMarks, int passMarks) {
        this(0L, studentDbId, subjectDbId, "", "", marksObtained, maxMarks, passMarks);
    }

    public MarksEntry(long dbId, long studentDbId, long subjectDbId,
                      String subjectCode, String subjectName,
                      int marksObtained, int maxMarks, int passMarks) {
        this.dbId = dbId;
        this.studentDbId = studentDbId;
        this.subjectDbId = subjectDbId;
        this.subjectCode = subjectCode != null ? subjectCode : "";
        this.subjectName = subjectName != null ? subjectName : "";
        this.marksObtained = marksObtained;
        this.maxMarks = maxMarks;
        this.passMarks = passMarks;
    }

    public long getDbId() {
        return dbId;
    }

    public void setDbId(long dbId) {
        this.dbId = dbId;
    }

    public long getStudentDbId() {
        return studentDbId;
    }

    public long getSubjectDbId() {
        return subjectDbId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public int getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(int marksObtained) {
        this.marksObtained = marksObtained;
    }

    public int getMaxMarks() {
        return maxMarks;
    }

    public int getPassMarks() {
        return passMarks;
    }

    public boolean isSubjectPassed() {
        return marksObtained >= passMarks;
    }

    public double getSubjectPercentage() {
        return maxMarks > 0 ? (marksObtained * 100.0) / maxMarks : 0.0;
    }
}
