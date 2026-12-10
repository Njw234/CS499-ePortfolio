package com.example.nickwilliamscs360project2.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.nickwilliamscs360project2.algorithms.InventoryIndex;
import com.example.nickwilliamscs360project2.model.Item;
import com.example.nickwilliamscs360project2.validation.InputValidator;
import com.example.nickwilliamscs360project2.validation.ValidationException;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Repository: the single entry point for inventory data.
 * Validates input, runs database work off the main thread, and publishes
 * the current item list as LiveData that the UI observes.
 *
 * Milestone Three: every time the list changes, the repository also rebuilds an
 * InventoryIndex (HashMaps plus a name-sorted list). The index is swapped in before
 * the list is posted, so anything reacting to the new list already sees a matching index.
 */
public class InventoryRepository {

    private final InventoryDataSource dataSource;
    private final Executor executor;
    private final MutableLiveData<List<Item>> items =
            new MutableLiveData<>(Collections.<Item>emptyList());

    // volatile: written on the background thread, read on the main thread.
    // The index itself is immutable, so swapping one reference is thread safe.
    private volatile InventoryIndex index = InventoryIndex.EMPTY;

    public InventoryRepository(InventoryDataSource dataSource, Executor executor) {
        this.dataSource = dataSource;
        this.executor = executor;
    }

    public LiveData<List<Item>> getItems() {
        return items;
    }

    /** Index that matches the most recently published list. */
    public InventoryIndex getIndex() {
        return index;
    }

    /** O(1) lookup by id using the index, replacing a loop over every row. */
    public Item findById(int id) {
        return index.findById(id);
    }

    /** Rebuilds the index, then publishes the list. Keeps the two in sync. */
    private void publish(List<Item> newItems) {
        index = InventoryIndex.build(newItems);
        items.postValue(newItems);
    }

    /** Reloads the list from storage. */
    public void refresh() {
        executor.execute(() -> {
            try {
                publish(dataSource.getAllItems());
            } catch (RuntimeException e) {
                ErrorHandler.toUserMessage("load inventory", e);
            }
        });
    }

    /** Validates first (on the caller's thread), then inserts in the background. */
    public void addItem(String name, int quantity, RepositoryCallback<Item> callback)
            throws ValidationException {
        String cleanName = InputValidator.validateItemName(name);
        int cleanQty = InputValidator.validateQuantity(quantity);
        // O(1) duplicate check with the name HashMap. Case-insensitive, so "Bolts" and "bolts" match.
        Item existing = index.findByName(cleanName);
        if (existing != null) {
            throw new ValidationException(existing.getName()
                    + " already exists. Use + and - to change its quantity.");
        }
        runAndReload("add item",
                () -> dataSource.insertItem(cleanName, cleanQty),
                new Item(0, cleanName, cleanQty),
                "Could not add " + cleanName,
                callback);
    }

    /** Sets a new quantity. Rejects negative or oversized values before touching the database. */
    public void updateQuantity(Item item, int newQuantity, RepositoryCallback<Item> callback)
            throws ValidationException {
        int cleanQty = InputValidator.validateQuantity(newQuantity);
        runAndReload("update quantity",
                () -> dataSource.updateQuantity(item.getId(), cleanQty),
                item.withQuantity(cleanQty),
                "Could not update " + item.getName(),
                callback);
    }

    public void deleteItem(Item item, RepositoryCallback<Item> callback) {
        runAndReload("delete item",
                () -> dataSource.deleteItem(item.getId()),
                item,
                "Could not delete " + item.getName(),
                callback);
    }

    private interface DbOperation {
        boolean run();
    }

    /** Shared background routine: run the write, refresh the list, report the outcome. */
    private void runAndReload(String operationName, DbOperation operation, Item result,
                              String failureMessage, RepositoryCallback<Item> callback) {
        executor.execute(() -> {
            try {
                if (operation.run()) {
                    publish(dataSource.getAllItems());
                    callback.onSuccess(result);
                } else {
                    callback.onError(failureMessage);
                }
            } catch (RuntimeException e) {
                callback.onError(ErrorHandler.toUserMessage(operationName, e));
            }
        });
    }
}
