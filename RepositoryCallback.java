package com.example.nickwilliamscs360project2.data;

/** Delivers the result of a background repository operation. */
public interface RepositoryCallback<T> {
    void onSuccess(T result);
    void onError(String message);
}
