package com.example.nickwilliamscs360project2.model;

import java.util.Objects;

/**
 * Model: a single inventory item.
 * Immutable so the UI can never change data without going through the ViewModel.
 */
public final class Item {

    private final int id;
    private final String name;
    private final int quantity;

    public Item(int id, String name, int quantity) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }

    public boolean isOutOfStock() { return quantity == 0; }

    /** Returns a copy of this item with a new quantity. */
    public Item withQuantity(int newQuantity) {
        return new Item(id, name, newQuantity);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Item)) return false;
        Item other = (Item) o;
        return id == other.id && quantity == other.quantity && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, quantity);
    }
}
