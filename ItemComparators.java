package com.example.nickwilliamscs360project2.algorithms;

import com.example.nickwilliamscs360project2.model.Item;

import java.util.Comparator;
import java.util.Locale;

/** Shared comparators and the single rule for normalizing names into lookup keys. */
public final class ItemComparators {

    private ItemComparators() { }

    /**
     * Case-insensitive key for a name. Used by the HashMap index, the prefix search
     * and the duplicate check, so all three agree on what "the same name" means.
     * Locale.ROOT avoids locale bugs such as the Turkish dotless i.
     */
    public static String key(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    /** Name order (case-insensitive), then id, so two items never compare as equal. */
    public static final Comparator<Item> BY_NAME =
            Comparator.comparing((Item item) -> key(item.getName()))
                    .thenComparingInt(Item::getId);

    public static final Comparator<Item> BY_QUANTITY =
            Comparator.comparingInt(Item::getQuantity);
}
