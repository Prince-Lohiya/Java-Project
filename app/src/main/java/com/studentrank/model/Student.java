package com.studentrank.model;

/**
 * Represents a student record in StudentRank.
 * Demonstrates:
 * - Lab 1: Encapsulation and constructor chaining with this(...)
 * - Lab 2: Inheritance (extends AcademicPerson) and @Override method overriding
 */
public class Student extends AcademicPerson {
    private String studentId;
    private String usn;
    private String className;
    private int semester;

    public Student(String studentId, String name, String usn) {
        this(studentId, name, usn, "Section A", "AIML", 3);
    }

    public Student(String studentId, String name, String usn, String className) {
        this(studentId, name, usn, className, "AIML", 3);
    }

    public Student(String studentId, String name, String usn, String className,
                   String department, int semester) {
        this(0L, studentId, name, usn, className, department, semester);
    }

    public Student(long dbId, String studentId, String name, String usn, String className,
                   String department, int semester) {
        super(dbId, name, department);
        this.studentId = studentId != null ? studentId.trim().toUpperCase() : "";
        this.usn = usn != null ? usn.trim().toUpperCase() : "";
        this.className = className != null ? className.trim() : "";
        this.semester = semester;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId != null ? studentId.trim().toUpperCase() : "";
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn != null ? usn.trim().toUpperCase() : "";
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className != null ? className.trim() : "";
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    @Override
    public String getDisplayLabel() {
        return getName() + " [" + usn + "]";
    }

    @Override
    public String getSummaryLine() {
        return "ID: " + studentId + " | USN: " + usn + " | Class: " + className
                + " | Sem " + semester + " (" + getDepartment() + ")";
    }
}
