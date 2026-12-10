package com.example.nickwilliamscs360project2.data;

import com.example.nickwilliamscs360project2.model.User;

/** Abstraction over user storage, so login logic can be tested without a database. */
public interface UserDataSource {
    boolean insertUser(String username, String password, String role);

    /** Returns the matching user, or null if the credentials are wrong. */
    User findByCredentials(String username, String password);
}
