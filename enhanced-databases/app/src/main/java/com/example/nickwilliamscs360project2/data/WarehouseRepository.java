package com.example.nickwilliamscs360project2.data;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Single entry point for all data access. Validates input, enforces roles,
 * and writes every change together with its audit record in one transaction.
 * All methods block, so call them from AppDatabase.IO, never the main thread.
 */
public class WarehouseRepository {

    private static final Pattern USERNAME_RULE = Pattern.compile("^[A-Za-z0-9_.-]{3,30}$");
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_ITEM_NAME_LENGTH = 50;
    private static final int MAX_QUANTITY = 100_000;

    // Used to keep login time the same whether or not the username exists
    private static final String DUMMY_SALT = PasswordHasher.newSalt();

    private final AppDatabase db;

    public WarehouseRepository(Context context) {
        db = AppDatabase.get(context);
    }

    // ---------- Accounts ----------

    public Result<User> register(String username, char[] password, String requestedRole) {
        try {
            if (username == null || !USERNAME_RULE.matcher(username).matches()) {
                return Result.failure("Username must be 3-30 letters, numbers, or . _ -");
            }
            if (password == null || password.length < MIN_PASSWORD_LENGTH) {
                return Result.failure("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
            }
            if (!Roles.isValid(requestedRole)) {
                return Result.failure("Unknown role");
            }

            return db.runInTransaction(() -> {
                // First account becomes the owner. After that, self sign-up can't grant elevated roles.
                boolean firstUser = db.userDao().count() == 0;
                String role = firstUser ? Roles.OWNER : requestedRole;
                if (!firstUser && !Roles.FLOOR_WORKER.equals(role)) {
                    return Result.<User>failure("Only a Business Owner can grant the " + requestedRole + " role");
                }
                if (db.userDao().findByUsername(username) != null) {
                    return Result.<User>failure("Username already exists");
                }

                User user = new User();
                user.username = username;
                user.passwordSalt = PasswordHasher.newSalt();
                user.iterations = PasswordHasher.ITERATIONS;
                user.passwordHash = PasswordHasher.hash(password, user.passwordSalt, user.iterations);
                user.role = role;
                user.createdAt = System.currentTimeMillis();
                user.id = db.userDao().insert(user);

                db.auditLogDao().insert(AuditLog.of(user.id, null, AuditLog.ACTION_REGISTER, "role=" + role));
                String msg = firstUser
                        ? "Account created as Business Owner (first account). You can now log in."
                        : "Account created! You can now log in.";
                return Result.success(user, msg);
            });
        } catch (SQLiteConstraintException e) {
            return Result.failure("Username already exists");
        } finally {
            PasswordHasher.wipe(password);
        }
    }

    public Result<User> login(String username, char[] password) {
        try {
            User user = db.userDao().findByUsername(username);
            if (user == null) {
                PasswordHasher.hash(password, DUMMY_SALT, PasswordHasher.ITERATIONS); // same cost as a real check
                db.auditLogDao().insert(AuditLog.of(null, null, AuditLog.ACTION_LOGIN_FAILED, "unknown user"));
                return Result.failure("Invalid credentials");
            }
            if (!PasswordHasher.verify(password, user.passwordSalt, user.iterations, user.passwordHash)) {
                db.auditLogDao().insert(AuditLog.of(user.id, null, AuditLog.ACTION_LOGIN_FAILED, null));
                return Result.failure("Invalid credentials");
            }
            db.auditLogDao().insert(AuditLog.of(user.id, null, AuditLog.ACTION_LOGIN, null));
            return Result.success(user, null);
        } finally {
            PasswordHasher.wipe(password);
        }
    }

    // ---------- Inventory ----------

    public List<InventoryItem> getItems(String query) {
        if (query == null || query.trim().isEmpty()) {
            return db.inventoryDao().getAll();
        }
        String escaped = query.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return db.inventoryDao().search("%" + escaped + "%");
    }

    public Result<InventoryItem> addItem(User actor, String name, int quantity) {
        if (actor == null || !Roles.canAddItems(actor.role)) {
            return Result.failure("Your role can't add items");
        }
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty() || clean.length() > MAX_ITEM_NAME_LENGTH) {
            return Result.failure("Item name must be 1-" + MAX_ITEM_NAME_LENGTH + " characters");
        }
        if (quantity < 0 || quantity > MAX_QUANTITY) {
            return Result.failure("Quantity must be between 0 and " + MAX_QUANTITY);
        }
        try {
            return db.runInTransaction(() -> {
                if (db.inventoryDao().findByName(clean) != null) {
                    return Result.<InventoryItem>failure(clean + " already exists");
                }
                InventoryItem item = new InventoryItem();
                item.name = clean;
                item.quantity = quantity;
                item.createdBy = actor.id;
                item.updatedAt = System.currentTimeMillis();
                item.id = db.inventoryDao().insert(item);
                db.auditLogDao().insert(AuditLog.of(actor.id, item.id, AuditLog.ACTION_ADD_ITEM,
                        clean + " qty=" + quantity));
                return Result.success(item, clean + " added");
            });
        } catch (SQLiteConstraintException e) {
            return Result.failure(clean + " already exists");
        }
    }

    /** delta is +1 or -1 from the UI. Returns the item with its new quantity. */
    public Result<InventoryItem> adjustQuantity(User actor, long itemId, int delta) {
        if (actor == null || !Roles.canAdjustQuantity(actor.role)) {
            return Result.failure("Your role can't change stock");
        }
        return db.runInTransaction(() -> {
            int changed = db.inventoryDao().adjustQuantity(itemId, delta, System.currentTimeMillis());
            InventoryItem item = db.inventoryDao().findById(itemId);
            if (item == null) {
                return Result.<InventoryItem>failure("Item no longer exists");
            }
            if (changed == 0) {
                return Result.<InventoryItem>failure("Quantity can't go below zero");
            }
            db.auditLogDao().insert(AuditLog.of(actor.id, itemId, AuditLog.ACTION_ADJUST_QTY,
                    (delta > 0 ? "+" : "") + delta + " -> " + item.quantity));
            return Result.success(item, null);
        });
    }

    public Result<Void> deleteItem(User actor, long itemId) {
        if (actor == null || !Roles.canDeleteItems(actor.role)) {
            return Result.failure("Only a Business Owner can delete items");
        }
        return db.runInTransaction(() -> {
            InventoryItem item = db.inventoryDao().findById(itemId);
            if (item == null || db.inventoryDao().deleteById(itemId) == 0) {
                return Result.<Void>failure("Item no longer exists");
            }
            db.auditLogDao().insert(AuditLog.of(actor.id, itemId, AuditLog.ACTION_DELETE_ITEM,
                    item.name + " (qty was " + item.quantity + ")"));
            return Result.<Void>success(null, item.name + " removed");
        });
    }
}
