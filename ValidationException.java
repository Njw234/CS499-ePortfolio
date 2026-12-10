package com.example.nickwilliamscs360project2.validation;

/** Thrown when user input fails validation. The message is safe to show to the user. */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
