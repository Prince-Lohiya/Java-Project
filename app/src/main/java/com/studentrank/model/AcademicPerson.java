package com.studentrank.model;

/**
 * Base entity representing an academic member.
 * Extended by Student to demonstrate inheritance and method overriding (Lab 2).
 */
public abstract class AcademicPerson {
    private long dbId;
    private String name;
    private String department;

    protected AcademicPerson(long dbId, String name, String department) {
        this.dbId = dbId;
        this.name = name != null ? name.trim() : "";
        this.department = department != null ? department.trim() : "";
    }

    public long getDbId() {
        return dbId;
    }

    public void setDbId(long dbId) {
        this.dbId = dbId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : "";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department != null ? department.trim() : "";
    }

    /**
     * Returns a formatted label for display; overridden by subclasses.
     */
    public String getDisplayLabel() {
        return name + " (" + department + ")";
    }

    /**
     * Returns a concise summary line; overridden by subclasses.
     */
    public String getSummaryLine() {
        return "Member: " + name;
    }
}
