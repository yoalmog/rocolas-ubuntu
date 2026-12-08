package com.rockola.security;

/** Minimal dependency-free smoke test; run via scripts/test-password-hasher.sh. */
public final class PasswordHasherSelfTest {
    public static void main(String[] args) {
        String hash = PasswordHasher.hash("correct horse battery staple");
        check(PasswordHasher.isHashed(hash), "hash format not recognized");
        check(PasswordHasher.verify("correct horse battery staple", hash), "valid password rejected");
        check(!PasswordHasher.verify("wrong password", hash), "invalid password accepted");
        check(PasswordHasher.verify("legacy123", "legacy123"), "legacy plaintext rejected");
        check(!PasswordHasher.verify("legacy124", "legacy123"), "wrong legacy password accepted");
        check(!PasswordHasher.verify(null, hash), "null password accepted");
        check(!PasswordHasher.isHashed("legacy123"), "legacy value misidentified as hash");
        System.out.println("PasswordHasherSelfTest: PASS");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
