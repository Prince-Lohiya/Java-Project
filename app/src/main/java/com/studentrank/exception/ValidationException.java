package com.studentrank.exception;

/**
 * User-defined checked exception for general input/domain validation failures
 * such as blank required fields or missing subjects.
 * Demonstrates Lab 4 (User-defined Exceptions).
 */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
