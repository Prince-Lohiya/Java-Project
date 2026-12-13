package com.studentrank.exception;

/**
 * User-defined checked exception thrown when entered marks or max marks
 * violate academic bounds (negative, exceeding max marks, or non-positive max).
 * Demonstrates Lab 4 (User-defined Exceptions).
 */
public class InvalidMarksException extends Exception {
    public InvalidMarksException(String message) {
        super(message);
    }

    public InvalidMarksException(String message, Throwable cause) {
        super(message, cause);
    }
}
