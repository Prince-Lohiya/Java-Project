package com.studentrank.model;

/**
 * Represents an academic subject with configurable maximum and passing marks.
 * Demonstrates Lab 1 constructor chaining via this(...).
 */
public class Subject {
    private long dbId;
    private String code;
    private String name;
    private int maxMarks;
    private int passMarks;

    public Subject(String code, String name) {
        this(code, name, 100, 40);
    }

    public Subject(String code, String name, int maxMarks, int passMarks) {
        this(0L, code, name, maxMarks, passMarks);
    }

    public Subject(long dbId, String code, String name, int maxMarks, int passMarks) {
        this.dbId = dbId;
        this.code = code != null ? code.trim().toUpperCase() : "";
        this.name = name != null ? name.trim() : "";
        this.maxMarks = maxMarks;
        this.passMarks = passMarks;
    }

    public long getDbId() {
        return dbId;
    }

    public void setDbId(long dbId) {
        this.dbId = dbId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code != null ? code.trim().toUpperCase() : "";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : "";
    }

    public int getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(int maxMarks) {
        this.maxMarks = maxMarks;
    }

    public int getPassMarks() {
        return passMarks;
    }

    public void setPassMarks(int passMarks) {
        this.passMarks = passMarks;
    }

    @Override
    public String toString() {
        return code + " - " + name + " (Max " + maxMarks + ")";
    }
}
