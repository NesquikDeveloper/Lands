// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Versioned salted PBKDF2 hashes. Legacy plaintext is accepted only for migration. */
public final class PasswordHasher {
    private static final String PREFIX = "pbkdf2-sha256$";
    private static final int ITERATIONS = 600000;
    private static final SecureRandom RANDOM = new SecureRandom();
    private PasswordHasher() {}
    public static boolean validNew(String password) { return password != null && password.length() >= 8 && password.length() <= 128; }
    public static boolean isHashed(String stored) { return stored != null && stored.startsWith(PREFIX); }
    public static String hash(String password) {
        if (password == null || password.isEmpty() || password.length() > 128) throw new IllegalArgumentException("Invalid password length");
        byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
        return PREFIX + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(derive(password,salt,ITERATIONS));
    }
    public static boolean verify(String password, String stored) {
        if (password == null || password.isEmpty() || password.length() > 128 || stored == null || stored.isEmpty()) return false;
        if (!isHashed(stored)) return MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8), stored.getBytes(StandardCharsets.UTF_8));
        try {
            String[] parts = stored.split("\\$", -1);
            if (parts.length != 4) return false;
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            if (iterations < 100000 || iterations > 2000000 || salt.length != 16 || expected.length != 32) return false;
            return MessageDigest.isEqual(expected, derive(password,salt,iterations));
        } catch (IllegalArgumentException ex) { return false; }
    }
    private static byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (java.security.GeneralSecurityException e) { throw new IllegalStateException("Password hashing unavailable",e); }
        finally { spec.clearPassword(); }
    }
}
