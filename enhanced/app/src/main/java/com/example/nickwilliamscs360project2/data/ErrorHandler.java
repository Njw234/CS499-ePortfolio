package com.example.nickwilliamscs360project2.data;

import android.util.Log;

/**
 * Centralized error handling. Every unexpected exception from the data layer passes
 * through here, gets logged once, and is turned into a message that is safe to show.
 * Raw exception text (table names, SQL) is never shown to the user.
 */
public final class ErrorHandler {

    private static final String TAG = "SmartInventory";
    public static final String GENERIC_MESSAGE = "Something went wrong. Please try again.";

    private ErrorHandler() { }

    public static String toUserMessage(String operation, Throwable error) {
        try {
            Log.e(TAG, "Failed to " + operation, error);
        } catch (RuntimeException ignored) {
            // android.util.Log is not available in local JVM unit tests
        }
        return GENERIC_MESSAGE;
    }
}
