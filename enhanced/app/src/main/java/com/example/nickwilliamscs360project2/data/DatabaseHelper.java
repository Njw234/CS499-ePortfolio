package com.example.nickwilliamscs360project2.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.nickwilliamscs360project2.model.Item;
import com.example.nickwilliamscs360project2.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of both data sources.
 * Changes from the original: it now returns model objects instead of raw Cursors,
 * so no Activity touches the database or column indexes directly.
 * Password hashing and the Room migration are planned for the database enhancement.
 */
public class DatabaseHelper extends SQLiteOpenHelper implements InventoryDataSource, UserDataSource {

    private static final String DATABASE_NAME = "warehouse.db";
    private static final int DATABASE_VERSION = 1;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";
    private static final String COL_ROLE = "role";

    // Inventory table
    private static final String TABLE_INVENTORY = "inventory";
    private static final String COL_ITEM_ID = "id";
    private static final String COL_ITEM_NAME = "item_name";
    private static final String COL_ITEM_QTY = "quantity";

    private static volatile DatabaseHelper instance;

    /** Single shared instance so every repository uses the same connection. */
    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT, " +
                COL_ROLE + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_INVENTORY + " (" +
                COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ITEM_NAME + " TEXT, " +
                COL_ITEM_QTY + " INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Versioned migrations replace this in the database enhancement
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVENTORY);
        onCreate(db);
    }

    // --- UserDataSource ---

    @Override
    public boolean insertUser(String username, String password, String role) {
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        values.put(COL_ROLE, role);
        return getWritableDatabase().insert(TABLE_USERS, null, values) != -1;
    }

    @Override
    public User findByCredentials(String username, String password) {
        // Parameterized query, and a try-with-resources so the Cursor always closes
        try (Cursor cursor = getReadableDatabase().query(TABLE_USERS,
                new String[]{COL_USER_ID, COL_USERNAME, COL_ROLE},
                COL_USERNAME + "=? AND " + COL_PASSWORD + "=?",
                new String[]{username, password}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return new User(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLE)));
            }
            return null;
        }
    }

    // --- InventoryDataSource ---

    @Override
    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABLE_INVENTORY,
                new String[]{COL_ITEM_ID, COL_ITEM_NAME, COL_ITEM_QTY},
                null, null, null, null, COL_ITEM_NAME + " COLLATE NOCASE")) {
            // Look up columns by name instead of the original hard-coded indexes 0, 1, 2
            int idCol = cursor.getColumnIndexOrThrow(COL_ITEM_ID);
            int nameCol = cursor.getColumnIndexOrThrow(COL_ITEM_NAME);
            int qtyCol = cursor.getColumnIndexOrThrow(COL_ITEM_QTY);
            while (cursor.moveToNext()) {
                items.add(new Item(cursor.getInt(idCol), cursor.getString(nameCol), cursor.getInt(qtyCol)));
            }
        }
        return items;
    }

    @Override
    public boolean insertItem(String name, int quantity) {
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_NAME, name);
        values.put(COL_ITEM_QTY, quantity);
        return getWritableDatabase().insert(TABLE_INVENTORY, null, values) != -1;
    }

    @Override
    public boolean updateQuantity(int id, int quantity) {
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_QTY, quantity);
        return getWritableDatabase().update(TABLE_INVENTORY, values,
                COL_ITEM_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }

    @Override
    public boolean deleteItem(int id) {
        return getWritableDatabase().delete(TABLE_INVENTORY,
                COL_ITEM_ID + "=?", new String[]{String.valueOf(id)}) > 0;
    }
}
