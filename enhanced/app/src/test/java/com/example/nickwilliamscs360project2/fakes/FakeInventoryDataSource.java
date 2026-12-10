package com.example.nickwilliamscs360project2.fakes;

import com.example.nickwilliamscs360project2.data.InventoryDataSource;
import com.example.nickwilliamscs360project2.model.Item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory stand-in for SQLite so repository and ViewModel logic can be tested on the JVM. */
public class FakeInventoryDataSource implements InventoryDataSource {

    private final Map<Integer, Item> items = new LinkedHashMap<>();
    private int nextId = 1;
    public boolean throwOnWrite = false;
    public int insertCalls = 0;

    @Override
    public List<Item> getAllItems() {
        return new ArrayList<>(items.values());
    }

    @Override
    public boolean insertItem(String name, int quantity) {
        insertCalls++;
        if (throwOnWrite) throw new IllegalStateException("disk I/O error");
        int id = nextId++;
        items.put(id, new Item(id, name, quantity));
        return true;
    }

    @Override
    public boolean updateQuantity(int id, int quantity) {
        if (throwOnWrite) throw new IllegalStateException("disk I/O error");
        Item item = items.get(id);
        if (item == null) return false;
        items.put(id, item.withQuantity(quantity));
        return true;
    }

    @Override
    public boolean deleteItem(int id) {
        if (throwOnWrite) throw new IllegalStateException("disk I/O error");
        return items.remove(id) != null;
    }
}
