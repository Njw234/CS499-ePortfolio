package com.example.nickwilliamscs360project2.algorithms;

import com.example.nickwilliamscs360project2.model.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Finds the items that most urgently need restocking.
 *
 * The original app only reacted when a single item hit exactly zero, and only
 * at the moment it was decremented. This class answers a better question:
 * "which items are at or below the threshold, most urgent first?"
 *
 * Approach: filter to low items (O(n)), build a min-heap keyed on quantity in O(n),
 * then poll the top k in O(k log n). Total O(n + k log n). Fully sorting every
 * item would cost O(n log n) even when only the top few are shown.
 */
public final class LowStockMonitor {

    public static final int DEFAULT_THRESHOLD = 5;
    public static final int DEFAULT_LIMIT = 3;

    private final int threshold;

    public LowStockMonitor(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative");
        }
        this.threshold = threshold;
    }

    public int getThreshold() { return threshold; }

    public boolean isLow(Item item) {
        return item.getQuantity() <= threshold;
    }

    /** Up to {@code limit} low-stock items, lowest quantity first (ties by name). */
    public List<Item> mostUrgent(List<Item> items, int limit) {
        if (items == null || items.isEmpty() || limit <= 0) {
            return Collections.emptyList();
        }
        List<Item> low = new ArrayList<>();
        for (Item item : items) {
            if (isLow(item)) {
                low.add(item);
            }
        }
        MinHeap<Item> heap = new MinHeap<>(low,
                ItemComparators.BY_QUANTITY.thenComparing(ItemComparators.BY_NAME));

        List<Item> result = new ArrayList<>(Math.min(limit, heap.size()));
        while (!heap.isEmpty() && result.size() < limit) {
            result.add(heap.poll());
        }
        return result;
    }

    /** Total number of items at or below the threshold. */
    public int countLow(List<Item> items) {
        int count = 0;
        if (items != null) {
            for (Item item : items) {
                if (isLow(item)) count++;
            }
        }
        return count;
    }
}
