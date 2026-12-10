package com.example.nickwilliamscs360project2.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface InventoryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(InventoryItem item);

    @Query("SELECT * FROM inventory ORDER BY item_name")
    List<InventoryItem> getAll();

    // Parameterized LIKE with an escape character so user input can't act as a wildcard
    @Query("SELECT * FROM inventory WHERE item_name LIKE :pattern ESCAPE '\\' ORDER BY item_name")
    List<InventoryItem> search(String pattern);

    @Query("SELECT * FROM inventory WHERE id = :id")
    InventoryItem findById(long id);

    @Query("SELECT * FROM inventory WHERE item_name = :name LIMIT 1")
    InventoryItem findByName(String name);

    /**
     * Atomic relative update. The database does the math, so two quick taps can't
     * overwrite each other, and the WHERE clause refuses to go below zero.
     * Returns the number of rows changed (0 = rejected).
     */
    @Query("UPDATE inventory SET quantity = quantity + :delta, updated_at = :now " +
            "WHERE id = :id AND quantity + :delta >= 0")
    int adjustQuantity(long id, int delta, long now);

    @Query("DELETE FROM inventory WHERE id = :id")
    int deleteById(long id);
}
