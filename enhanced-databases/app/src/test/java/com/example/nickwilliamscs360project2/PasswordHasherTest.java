package com.example.nickwilliamscs360project2;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.example.nickwilliamscs360project2.data.PasswordHasher;
import com.example.nickwilliamscs360project2.data.Roles;

import org.junit.Test;

public class PasswordHasherTest {

    private static final int ITER = PasswordHasher.ITERATIONS;

    @Test
    public void correctPasswordVerifies() {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("correct horse".toCharArray(), salt, ITER);
        assertTrue(PasswordHasher.verify("correct horse".toCharArray(), salt, ITER, hash));
    }

    @Test
    public void wrongPasswordFails() {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("correct horse".toCharArray(), salt, ITER);
        assertFalse(PasswordHasher.verify("Correct horse".toCharArray(), salt, ITER, hash));
    }

    @Test
    public void samePasswordDifferentSaltGivesDifferentHash() {
        String a = PasswordHasher.hash("password123".toCharArray(), PasswordHasher.newSalt(), ITER);
        String b = PasswordHasher.hash("password123".toCharArray(), PasswordHasher.newSalt(), ITER);
        assertNotEquals(a, b);
    }

    @Test
    public void hashIsNotPlainText() {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("password123".toCharArray(), salt, ITER);
        assertFalse(hash.contains("password123"));
        assertEquals(44, hash.length()); // 32-byte key, Base64 encoded
    }

    @Test
    public void wipeClearsBuffer() {
        char[] pw = "secret".toCharArray();
        PasswordHasher.wipe(pw);
        for (char c : pw) assertEquals('\0', c);
    }

    @Test
    public void rolePermissions() {
        assertTrue(Roles.canAdjustQuantity(Roles.FLOOR_WORKER));
        assertFalse(Roles.canAddItems(Roles.FLOOR_WORKER));
        assertFalse(Roles.canDeleteItems(Roles.FLOOR_WORKER));
        assertTrue(Roles.canAddItems(Roles.MANAGER));
        assertFalse(Roles.canDeleteItems(Roles.MANAGER));
        assertTrue(Roles.canDeleteItems(Roles.OWNER));
        assertFalse(Roles.isValid("Admin"));
    }
}
