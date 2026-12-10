package com.example.nickwilliamscs360project2.data;

import com.example.nickwilliamscs360project2.model.Item;

import java.util.List;

/**
 * Abstraction over inventory storage. The repository depends on this interface,
 * not on SQLite, so it can be unit tested with an in-memory fake.
 */
public interface InventoryDataSource {
    List<Item> getAllItems();
    boolean insertItem(String name, int quantity);
    boolean updateQuantity(int id, int quantity);
    boolean deleteItem(int id);
}
