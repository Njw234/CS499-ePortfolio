package com.example.nickwilliamscs360project2.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Room database for the app. Replaces the hand-written DatabaseHelper.
 *
 * Version history:
 *   1 = original SQLiteOpenHelper schema (plain-text passwords, no constraints)
 *   2 = Room schema: hashed passwords, unique/NOT NULL constraints, foreign keys,
 *       indexes, audit log, and triggers that block negative stock.
 */
@Database(entities = {User.class, InventoryItem.class, AuditLog.class},
        version = 2,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public static final String DB_NAME = "warehouse.db";

    /** Room refuses main-thread queries, so all database work runs here (one thread = ordered writes). */
    public static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private static volatile AppDatabase instance;

    public abstract UserDao userDao();
    public abstract InventoryDao inventoryDao();
    public abstract AuditLogDao auditLogDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, DB_NAME)
                            .addMigrations(MIGRATION_1_2)
                            .addCallback(CREATE_TRIGGERS)
                            // No destructive fallback: an unplanned schema change should fail loudly,
                            // not wipe the warehouse data like the old onUpgrade did.
                            .build();
                }
            }
        }
        return instance;
    }

    // ---------- Database-level rules (triggers) ----------

    private static void createTriggers(SupportSQLiteDatabase db) {
        db.execSQL("CREATE TRIGGER IF NOT EXISTS trg_inventory_qty_insert " +
                "BEFORE INSERT ON inventory WHEN NEW.quantity < 0 " +
                "BEGIN SELECT RAISE(ABORT, 'quantity cannot be negative'); END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS trg_inventory_qty_update " +
                "BEFORE UPDATE OF quantity ON inventory WHEN NEW.quantity < 0 " +
                "BEGIN SELECT RAISE(ABORT, 'quantity cannot be negative'); END");
        // Audit history is append-only. (user_id is left out so ON DELETE SET NULL still works.)
        db.execSQL("CREATE TRIGGER IF NOT EXISTS trg_audit_no_update " +
                "BEFORE UPDATE OF item_id, action, details, timestamp ON audit_log " +
                "BEGIN SELECT RAISE(ABORT, 'audit log is append-only'); END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS trg_audit_no_delete " +
                "BEFORE DELETE ON audit_log " +
                "BEGIN SELECT RAISE(ABORT, 'audit log is append-only'); END");
    }

    /** Fresh installs: Room creates the tables, then we add the triggers. */
    private static final RoomDatabase.Callback CREATE_TRIGGERS = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            createTriggers(db);
        }
    };

    // ---------- Version 1 -> 2 migration (keeps existing data) ----------

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            long now = System.currentTimeMillis();

            // 1. Move the old tables aside
            db.execSQL("ALTER TABLE users RENAME TO users_v1");
            db.execSQL("ALTER TABLE inventory RENAME TO inventory_v1");

            // 2. Create the new schema (must match the @Entity classes exactly)
            db.execSQL("CREATE TABLE IF NOT EXISTS `users` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`username` TEXT NOT NULL COLLATE NOCASE, " +
                    "`password_hash` TEXT NOT NULL, " +
                    "`password_salt` TEXT NOT NULL, " +
                    "`iterations` INTEGER NOT NULL, " +
                    "`role` TEXT NOT NULL, " +
                    "`created_at` INTEGER NOT NULL)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_username` ON `users` (`username`)");

            db.execSQL("CREATE TABLE IF NOT EXISTS `inventory` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`item_name` TEXT NOT NULL COLLATE NOCASE, " +
                    "`quantity` INTEGER NOT NULL, " +
                    "`created_by` INTEGER, " +
                    "`updated_at` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`created_by`) REFERENCES `users`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_inventory_item_name` ON `inventory` (`item_name`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_inventory_created_by` ON `inventory` (`created_by`)");

            db.execSQL("CREATE TABLE IF NOT EXISTS `audit_log` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER, " +
                    "`item_id` INTEGER, " +
                    "`action` TEXT NOT NULL, " +
                    "`details` TEXT, " +
                    "`timestamp` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`user_id`) REFERENCES `users`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE SET NULL )");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_log_user_id` ON `audit_log` (`user_id`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_log_item_id` ON `audit_log` (`item_id`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_log_timestamp` ON `audit_log` (`timestamp`)");

            // 3. Copy users, hashing each plain-text password on the way in
            int usersMigrated = 0;
            try (Cursor c = db.query("SELECT id, username, password, role FROM users_v1")) {
                while (c.moveToNext()) {
                    String username = c.isNull(1) ? null : c.getString(1).trim();
                    String password = c.isNull(2) ? null : c.getString(2);
                    if (username == null || username.isEmpty() || password == null) continue;

                    String role = c.isNull(3) ? null : c.getString(3);
                    if (!Roles.isValid(role)) role = Roles.FLOOR_WORKER;

                    String salt = PasswordHasher.newSalt();
                    char[] pw = password.toCharArray();
                    ContentValues v = new ContentValues();
                    v.put("id", c.getLong(0));
                    v.put("username", username);
                    v.put("password_hash", PasswordHasher.hash(pw, salt, PasswordHasher.ITERATIONS));
                    v.put("password_salt", salt);
                    v.put("iterations", PasswordHasher.ITERATIONS);
                    v.put("role", role);
                    v.put("created_at", now);
                    PasswordHasher.wipe(pw);
                    // IGNORE: old names were case-sensitive, so "Nick" and "nick" could both exist
                    if (db.insert("users", SQLiteDatabase.CONFLICT_IGNORE, v) != -1) usersMigrated++;
                }
            }

            // 4. Copy inventory: trim names, merge case-insensitive duplicates, clamp negatives to 0
            db.execSQL("INSERT INTO inventory (id, item_name, quantity, created_by, updated_at) " +
                    "SELECT MIN(id), TRIM(item_name), SUM(MAX(COALESCE(quantity, 0), 0)), NULL, " + now + " " +
                    "FROM inventory_v1 " +
                    "WHERE item_name IS NOT NULL AND TRIM(item_name) <> '' " +
                    "GROUP BY TRIM(item_name) COLLATE NOCASE");

            // 5. Remove the old tables, add rules, and record the migration
            db.execSQL("DROP TABLE users_v1");
            db.execSQL("DROP TABLE inventory_v1");
            createTriggers(db);

            ContentValues log = new ContentValues();
            log.put("action", "MIGRATE_V1_V2");
            log.put("details", "Migrated " + usersMigrated + " users; passwords hashed with PBKDF2");
            log.put("timestamp", now);
            db.insert("audit_log", SQLiteDatabase.CONFLICT_ABORT, log);
        }
    };
}
