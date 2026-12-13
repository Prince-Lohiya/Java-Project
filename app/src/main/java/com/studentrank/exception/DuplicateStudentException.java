package com.studentrank.exception;

/**
 * User-defined checked exception thrown when creating or updating a student
 * with an existing Student ID or USN/Roll Number.
 * Demonstrates Lab 4 (User-defined Exceptions).
 */
public class DuplicateStudentException extends Exception {
    public DuplicateStudentException(String message) {
        super(message);
    }
}
