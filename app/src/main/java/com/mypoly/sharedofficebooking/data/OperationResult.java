package com.mypoly.sharedofficebooking.data;

public class OperationResult<T> {
    private final boolean success;
    private final T data;
    private final String message;

    private OperationResult(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    public static <T> OperationResult<T> success(T data, String message) {
        return new OperationResult<>(true, data, message);
    }

    public static <T> OperationResult<T> failure(String message) {
        return new OperationResult<>(false, null, message);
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