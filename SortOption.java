package com.example.nickwilliamscs360project2.algorithms;

import com.example.nickwilliamscs360project2.model.Item;

import java.util.Comparator;

/**
 * The sort orders the inventory screen offers.
 * Every comparator ends with a tie-breaker on name and then id, so the order is
 * always fully defined and the list never reshuffles between refreshes.
 */
public enum SortOption {

    NAME_A_TO_Z("Name (A-Z)", ItemComparators.BY_NAME),
    NAME_Z_TO_A("Name (Z-A)", ItemComparators.BY_NAME.reversed()),
    QUANTITY_LOW_TO_HIGH("Quantity (low-high)",
            ItemComparators.BY_QUANTITY.thenComparing(ItemComparators.BY_NAME)),
    QUANTITY_HIGH_TO_LOW("Quantity (high-low)",
            ItemComparators.BY_QUANTITY.reversed().thenComparing(ItemComparators.BY_NAME));

    private final String label;
    private final Comparator<Item> comparator;

    SortOption(String label, Comparator<Item> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String getLabel() { return label; }

    public Comparator<Item> comparator() { return comparator; }

    @Override
    public String toString() { return label; }   // used directly by the Spinner adapter
}
