package com.example.nickwilliamscs360project2.data;

/** Simple success/failure wrapper so the UI can show a message without catching exceptions. */
public final class Result<T> {

    public final boolean ok;
    public final T data;
    public final String message;

    private Result(boolean ok, T data, String message) {
        this.ok = ok;
        this.data = data;
        this.message = message;
    }

    public static <T> Result<T> success(T data, String message) { return new Result<>(true, data, message); }

    public static <T> Result<T> failure(String message) { return new Result<>(false, null, message); }
}
