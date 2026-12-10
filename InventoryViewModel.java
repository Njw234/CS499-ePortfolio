package com.example.nickwilliamscs360project2.ui.inventory;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.nickwilliamscs360project2.algorithms.InventoryIndex;
import com.example.nickwilliamscs360project2.algorithms.LowStockMonitor;
import com.example.nickwilliamscs360project2.algorithms.MergeSort;
import com.example.nickwilliamscs360project2.algorithms.SortOption;
import com.example.nickwilliamscs360project2.data.InventoryRepository;
import com.example.nickwilliamscs360project2.data.RepositoryCallback;
import com.example.nickwilliamscs360project2.model.Item;
import com.example.nickwilliamscs360project2.ui.Event;
import com.example.nickwilliamscs360project2.validation.InputValidator;
import com.example.nickwilliamscs360project2.validation.ValidationException;

import java.util.Collections;
import java.util.List;

/**
 * ViewModel for the inventory screen. Holds UI state and survives rotation.
 * It has no Android View references, so all of its logic is unit tested on the JVM.
 *
 * Milestone Three adds three derived lists, all recalculated automatically
 * whenever their inputs change:
 *   visibleItems: prefix search (binary search on the index) + merge sort
 *   lowStock:     the most urgent items, picked with a min-heap
 */
public class InventoryViewModel extends ViewModel {

    private final InventoryRepository repository;
    private final LowStockMonitor lowStockMonitor;

    private final MutableLiveData<Event<String>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Item>> outOfStock = new MutableLiveData<>();

    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final MutableLiveData<SortOption> sortOption = new MutableLiveData<>(SortOption.NAME_A_TO_Z);
    private final MediatorLiveData<List<Item>> visibleItems = new MediatorLiveData<>();
    private final MediatorLiveData<List<Item>> lowStock = new MediatorLiveData<>();

    public InventoryViewModel(InventoryRepository repository) {
        this(repository, new LowStockMonitor(LowStockMonitor.DEFAULT_THRESHOLD));
    }

    public InventoryViewModel(InventoryRepository repository, LowStockMonitor lowStockMonitor) {
        this.repository = repository;
        this.lowStockMonitor = lowStockMonitor;

        // Any change to the data, the search text or the sort order rebuilds the visible list
        visibleItems.addSource(repository.getItems(), items -> updateVisibleItems());
        visibleItems.addSource(query, text -> updateVisibleItems());
        visibleItems.addSource(sortOption, option -> updateVisibleItems());

        lowStock.addSource(repository.getItems(), items ->
                lowStock.setValue(lowStockMonitor.mostUrgent(items, LowStockMonitor.DEFAULT_LIMIT)));

        repository.refresh();
    }

    /** Raw list straight from storage. */
    public LiveData<List<Item>> getItems() { return repository.getItems(); }

    /** The list the screen shows: filtered by the search text and sorted by the chosen option. */
    public LiveData<List<Item>> getVisibleItems() { return visibleItems; }

    /** Up to three items at or below the low-stock threshold, lowest quantity first. */
    public LiveData<List<Item>> getLowStock() { return lowStock; }

    public LiveData<SortOption> getSortOption() { return sortOption; }

    public int getLowStockThreshold() { return lowStockMonitor.getThreshold(); }

    /** One-time messages for the user (success and error toasts). */
    public LiveData<Event<String>> getMessage() { return message; }

    /** Fires when an item reaches zero, so the View can show an alert or SMS. */
    public LiveData<Event<Item>> getOutOfStock() { return outOfStock; }

    public void onSearchChanged(String text) {
        String next = text == null ? "" : text;
        if (!next.equals(query.getValue())) {
            query.setValue(next);
        }
    }

    public void onSortSelected(SortOption option) {
        if (option != null && option != sortOption.getValue()) {
            sortOption.setValue(option);
        }
    }

    private void updateVisibleItems() {
        List<Item> items = repository.getItems().getValue();
        if (items == null || items.isEmpty()) {
            visibleItems.setValue(Collections.<Item>emptyList());
            return;
        }
        String text = query.getValue();
        SortOption option = sortOption.getValue() == null ? SortOption.NAME_A_TO_Z : sortOption.getValue();

        // Search first so the sort only runs on the matching items.
        InventoryIndex index = repository.getIndex();
        List<Item> matches = (text == null || text.trim().isEmpty())
                ? items
                : index.searchByPrefix(text);
        visibleItems.setValue(MergeSort.sort(matches, option.comparator()));
    }

    /** Called with the raw text from the Add Item dialog. */
    public void onAddItem(String name, String quantityText) {
        try {
            int quantity = InputValidator.parseQuantity(quantityText);
            repository.addItem(name, quantity, new RepositoryCallback<Item>() {
                @Override public void onSuccess(Item item) { postMessage(item.getName() + " added"); }
                @Override public void onError(String error) { postMessage(error); }
            });
        } catch (ValidationException e) {
            postMessage(e.getMessage());
        }
    }

    public void onIncrement(Item item) {
        changeQuantity(item, item.getQuantity() + 1);
    }

    public void onDecrement(Item item) {
        if (item.getQuantity() == 0) {
            postMessage(item.getName() + " is already out of stock");
            return;
        }
        changeQuantity(item, item.getQuantity() - 1);
    }

    public void onDelete(Item item) {
        repository.deleteItem(item, new RepositoryCallback<Item>() {
            @Override public void onSuccess(Item deleted) { postMessage(deleted.getName() + " removed"); }
            @Override public void onError(String error) { postMessage(error); }
        });
    }

    private void changeQuantity(Item item, int newQuantity) {
        boolean wasLow = lowStockMonitor.isLow(item);
        try {
            repository.updateQuantity(item, newQuantity, new RepositoryCallback<Item>() {
                @Override
                public void onSuccess(Item updated) {
                    if (updated.isOutOfStock()) {
                        outOfStock.postValue(new Event<>(updated));
                    } else if (!wasLow && lowStockMonitor.isLow(updated)) {
                        // Warn once, at the moment the item crosses the threshold
                        postMessage(updated.getName() + " is running low ("
                                + updated.getQuantity() + " left)");
                    }
                }
                @Override public void onError(String error) { postMessage(error); }
            });
        } catch (ValidationException e) {
            postMessage(e.getMessage());
        }
    }

    private void postMessage(String text) {
        message.postValue(new Event<>(text));
    }
}
