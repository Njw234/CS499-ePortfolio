package com.example.nickwilliamscs360project2.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Append-only record of every change to inventory and accounts.
 * item_id has no foreign key on purpose so history survives item deletion.
 */
@Entity(tableName = "audit_log",
        indices = {
                @Index(value = "user_id"),
                @Index(value = "item_id"),
                @Index(value = "timestamp")
        },
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "id",
                childColumns = "user_id",
                onDelete = ForeignKey.SET_NULL))
public class AuditLog {

    public static final String ACTION_REGISTER = "REGISTER";
    public static final String ACTION_LOGIN = "LOGIN";
    public static final String ACTION_LOGIN_FAILED = "LOGIN_FAILED";
    public static final String ACTION_ADD_ITEM = "ADD_ITEM";
    public static final String ACTION_ADJUST_QTY = "ADJUST_QTY";
    public static final String ACTION_DELETE_ITEM = "DELETE_ITEM";

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @Nullable
    @ColumnInfo(name = "user_id")
    public Long userId;

    @Nullable
    @ColumnInfo(name = "item_id")
    public Long itemId;

    @NonNull
    @ColumnInfo(name = "action")
    public String action = "";

    @Nullable
    @ColumnInfo(name = "details")
    public String details;

    @ColumnInfo(name = "timestamp")
    public long timestamp;

    public static AuditLog of(@Nullable Long userId, @Nullable Long itemId,
                              @NonNull String action, @Nullable String details) {
        AuditLog log = new AuditLog();
        log.userId = userId;
        log.itemId = itemId;
        log.action = action;
        log.details = details;
        log.timestamp = System.currentTimeMillis();
        return log;
    }
}
