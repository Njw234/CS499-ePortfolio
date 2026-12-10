package com.example.nickwilliamscs360project2.model;

/**
 * Model: an authenticated user. The password is intentionally not stored here
 * so it never travels past the data layer.
 */
public final class User {

    private final int id;
    private final String username;
    private final String role;

    public User(int id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
}
