package com.example.nickwilliamscs360project2.algorithms;

import com.example.nickwilliamscs360project2.model.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable lookup structures built from one snapshot of the inventory.
 *
 *   byId:        HashMap, O(1) average lookup by database id
 *   byName:      HashMap, O(1) average lookup by case-insensitive name
 *   sortedByName: list sorted once with MergeSort, searched with binary search
 *
 * The original app found items by looping over every row (O(n) per lookup).
 * Building the index costs O(n log n) once per data change, and every lookup after
 * that is O(1) or O(log n). Lookups and searches happen far more often than writes,
 * so this trade of a little extra memory for speed is worth it.
 *
 * The repository builds a fresh index each time the list changes and swaps it in
 * as a single reference, so readers never see a half-built index.
 */
public final class InventoryIndex {

    public static final InventoryIndex EMPTY = new InventoryIndex(Collections.<Item>emptyList());

    private final Map<Integer, Item> byId;
    private final Map<String, Item> byName;
    private final List<Item> sortedByName;

    private InventoryIndex(List<Item> items) {
        // Sizing the maps up front avoids rehashing while they fill
        int capacity = (int) (items.size() / 0.75f) + 1;
        Map<Integer, Item> ids = new HashMap<>(capacity);
        Map<String, Item> names = new HashMap<>(capacity);
        for (Item item : items) {
            ids.put(item.getId(), item);
            names.put(ItemComparators.key(item.getName()), item);
        }
        this.byId = Collections.unmodifiableMap(ids);
        this.byName = Collections.unmodifiableMap(names);
        this.sortedByName = Collections.unmodifiableList(MergeSort.sort(items, ItemComparators.BY_NAME));
    }

    public static InventoryIndex build(List<Item> items) {
        return items == null || items.isEmpty() ? EMPTY : new InventoryIndex(items);
    }

    public Item findById(int id) {
        return byId.get(id);
    }

    public Item findByName(String name) {
        return byName.get(ItemComparators.key(name));
    }

    public boolean containsName(String name) {
        return byName.containsKey(ItemComparators.key(name));
    }

    public int size() {
        return byId.size();
    }

    /** All items in name order. */
    public List<Item> allByName() {
        return sortedByName;
    }

    /**
     * Items whose name starts with the prefix, in name order.
     * Binary search finds where the matches begin in O(log n), then the matches are
     * read off in order, so the total cost is O(log n + k) for k results.
     * A plain loop over the list would cost O(n) on every keystroke.
     */
    public List<Item> searchByPrefix(String prefix) {
        String key = ItemComparators.key(prefix);
        if (key.isEmpty()) {
            return sortedByName;
        }
        int start = lowerBound(key);
        List<Item> matches = new ArrayList<>();
        for (int i = start; i < sortedByName.size(); i++) {
            Item item = sortedByName.get(i);
            if (!ItemComparators.key(item.getName()).startsWith(key)) {
                break;   // sorted order means nothing after this can match
            }
            matches.add(item);
        }
        return matches;
    }

    /** Index of the first item whose name key is >= the target (binary search). */
    private int lowerBound(String target) {
        int low = 0;
        int high = sortedByName.size();   // exclusive
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (ItemComparators.key(sortedByName.get(mid).getName()).compareTo(target) < 0) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }
}
