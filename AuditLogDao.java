package com.example.nickwilliamscs360project2.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AuditLogDao {

    @Insert
    long insert(AuditLog log);

    @Query("SELECT * FROM audit_log ORDER BY timestamp DESC LIMIT :limit")
    List<AuditLog> recent(int limit);

    @Query("SELECT * FROM audit_log WHERE item_id = :itemId ORDER BY timestamp DESC")
    List<AuditLog> forItem(long itemId);
}
