package com.example.nickwilliamscs360project2.fakes;

import com.example.nickwilliamscs360project2.data.UserDataSource;
import com.example.nickwilliamscs360project2.model.User;

import java.util.HashMap;
import java.util.Map;

/** In-memory user store for login tests. */
public class FakeUserDataSource implements UserDataSource {

    private final Map<String, String[]> users = new HashMap<>();
    private int nextId = 1;

    @Override
    public boolean insertUser(String username, String password, String role) {
        if (users.containsKey(username)) return false;
        users.put(username, new String[]{password, role, String.valueOf(nextId++)});
        return true;
    }

    @Override
    public User findByCredentials(String username, String password) {
        String[] row = users.get(username);
        if (row == null || !row[0].equals(password)) return null;
        return new User(Integer.parseInt(row[2]), username, row[1]);
    }
}
