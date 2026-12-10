package com.example.nickwilliamscs360project2.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Inventory item. Names are unique (case-insensitive) so duplicates can't be created.
 * created_by links to the user who added the item; if that user is removed the link is cleared.
 * Negative quantities are blocked by triggers (see AppDatabase).
 */
@Entity(tableName = "inventory",
        indices = {
                @Index(value = "item_name", unique = true),
                @Index(value = "created_by")
        },
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "id",
                childColumns = "created_by",
                onDelete = ForeignKey.SET_NULL))
public class InventoryItem {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @NonNull
    @ColumnInfo(name = "item_name", collate = ColumnInfo.NOCASE)
    public String name = "";

    @ColumnInfo(name = "quantity")
    public int quantity;

    @Nullable
    @ColumnInfo(name = "created_by")
    public Long createdBy;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;
}
