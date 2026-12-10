# Enhancement Three: Databases

Milestone Four version of Smart Inventory. The hand-written SQLite `DatabaseHelper` is replaced with Room.

- `data/AppDatabase.java`: Room database with a versioned v1 to v2 migration that keeps existing data
- `data/User.java`, `InventoryItem.java`, `AuditLog.java`: entities with constraints, foreign keys, and indexes
- `data/*Dao.java`: data access objects
- `data/PasswordHasher.java`: salted PBKDF2 password hashing
- `data/Roles.java`, `Session.java`, `WarehouseRepository.java`: role enforcement and audit logging
- `PasswordHasherTest.java`: unit tests for hashing
