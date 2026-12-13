package com.studentrank.model;

/**
 * Generic result container used across repository and background worker callbacks.
 * Demonstrates Lab 5 (Generics).
 *
 * @param <T> payload type
 */
public class ResultWrapper<T> {
    private final boolean success;
    private final T data;
    private final String message;

    private ResultWrapper(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    public static <T> ResultWrapper<T> ok(T data) {
        return new ResultWrapper<>(true, data, "");
    }

    public static <T> ResultWrapper<T> ok(T data, String message) {
        return new ResultWrapper<>(true, data, message);
    }

    public static <T> ResultWrapper<T> error(String message) {
        return new ResultWrapper<>(false, null, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }
}
