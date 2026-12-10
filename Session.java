package com.example.nickwilliamscs360project2.data;

/** Holds the signed-in user for the life of the app process. */
public final class Session {

    private static User current;

    private Session() { }

    public static synchronized void start(User user) { current = user; }

    public static synchronized User current() { return current; }

    public static synchronized void end() { current = null; }
}
