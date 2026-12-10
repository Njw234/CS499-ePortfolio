package com.example.nickwilliamscs360project2.data;

import com.example.nickwilliamscs360project2.model.User;
import com.example.nickwilliamscs360project2.validation.InputValidator;
import com.example.nickwilliamscs360project2.validation.ValidationException;

import java.util.concurrent.Executor;

/** Repository for accounts. Validates credentials and runs lookups off the main thread. */
public class UserRepository {

    private final UserDataSource dataSource;
    private final Executor executor;

    public UserRepository(UserDataSource dataSource, Executor executor) {
        this.dataSource = dataSource;
        this.executor = executor;
    }

    public void login(String username, String password, RepositoryCallback<User> callback)
            throws ValidationException {
        String cleanUser = InputValidator.validateUsername(username);
        String cleanPass = InputValidator.requirePassword(password);
        executor.execute(() -> {
            try {
                User user = dataSource.findByCredentials(cleanUser, cleanPass);
                if (user != null) {
                    callback.onSuccess(user);
                } else {
                    // Same message for unknown user and wrong password, so usernames can't be probed
                    callback.onError("Invalid username or password");
                }
            } catch (RuntimeException e) {
                callback.onError(ErrorHandler.toUserMessage("log in", e));
            }
        });
    }

    public void register(String username, String password, String role,
                         RepositoryCallback<String> callback) throws ValidationException {
        String cleanUser = InputValidator.validateUsername(username);
        String cleanPass = InputValidator.validateNewPassword(password);
        String cleanRole = InputValidator.validateRole(role);
        executor.execute(() -> {
            try {
                if (dataSource.insertUser(cleanUser, cleanPass, cleanRole)) {
                    callback.onSuccess(cleanUser);
                } else {
                    callback.onError("Username already exists");
                }
            } catch (RuntimeException e) {
                callback.onError(ErrorHandler.toUserMessage("create account", e));
            }
        });
    }
}
