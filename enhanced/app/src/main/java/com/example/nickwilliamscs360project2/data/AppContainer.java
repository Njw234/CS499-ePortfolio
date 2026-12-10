package com.example.nickwilliamscs360project2.data;

import android.content.Context;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Simple manual dependency injection. Builds the repositories once and shares them,
 * so every screen works from the same data and background thread.
 */
public final class AppContainer {

    private static volatile AppContainer instance;

    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    private AppContainer(Context context) {
        DatabaseHelper db = DatabaseHelper.getInstance(context);
        ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
        inventoryRepository = new InventoryRepository(db, dbExecutor);
        userRepository = new UserRepository(db, dbExecutor);
    }

    public static AppContainer get(Context context) {
        if (instance == null) {
            synchronized (AppContainer.class) {
                if (instance == null) {
                    instance = new AppContainer(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    public InventoryRepository getInventoryRepository() { return inventoryRepository; }
    public UserRepository getUserRepository() { return userRepository; }
}
