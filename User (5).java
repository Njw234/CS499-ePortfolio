package com.example.nickwilliamscs360project2.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * App user. Passwords are never stored; only a salted PBKDF2 hash.
 * Usernames are unique and case-insensitive (NOCASE collation + unique index).
 */
@Entity(tableName = "users",
        indices = {@Index(value = "username", unique = true)})
public class User {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @NonNull
    @ColumnInfo(name = "username", collate = ColumnInfo.NOCASE)
    public String username = "";

    @NonNull
    @ColumnInfo(name = "password_hash")
    public String passwordHash = "";

    @NonNull
    @ColumnInfo(name = "password_salt")
    public String passwordSalt = "";

    // Stored per user so the work factor can be raised later without breaking old accounts
    @ColumnInfo(name = "iterations")
    public int iterations;

    @NonNull
    @ColumnInfo(name = "role")
    public String role = Roles.FLOOR_WORKER;

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
