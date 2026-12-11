// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database;

/** Reads deployment settings from JVM properties first, then environment variables. */
public final class StoreSettings {
    private StoreSettings() {}
    public static String get(String key, String fallback) {
        String value = System.getProperty(key);
        if (value == null) value = System.getenv(key);
        return value == null ? fallback : value;
    }
    public static String required(String key) {
        String value = get(key, "");
        if (value.trim().isEmpty()) throw new IllegalStateException("Missing setting: " + key);
        return value;
    }
}
