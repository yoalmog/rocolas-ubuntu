package com.rockola.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
    @Test
    void verifiesMatchingPasswordAndRejectsWrongPassword() {
        String hash = PasswordHasher.hash("1234");
        assertTrue(PasswordHasher.verify("1234", hash));
        assertFalse(PasswordHasher.verify("wrong", hash));
    }

    @Test
    void supportsLegacyPlainTextForMigration() {
        assertTrue(PasswordHasher.verify("1234", "1234"));
        assertFalse(PasswordHasher.verify("wrong", "1234"));
    }
}
