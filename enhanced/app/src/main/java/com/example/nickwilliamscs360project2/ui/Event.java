package com.example.nickwilliamscs360project2.ui;

/**
 * Wraps a one-time message (toast, navigation) in LiveData so it is not
 * shown again after a screen rotation.
 */
public class Event<T> {

    private final T content;
    private boolean handled = false;

    public Event(T content) {
        this.content = content;
    }

    /** Returns the content once, then null on every later call. */
    public T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }

    /** Returns the content even if already handled. Used by tests. */
    public T peekContent() {
        return content;
    }
}
