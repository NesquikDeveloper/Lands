// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database;

import com.google.gson.*;
import java.util.*;
import java.util.stream.Collectors;

/** Domain-independent JSON records keyed by the original immutable id. */
public interface DocumentRepository {
    JsonObject find(Object id);
    /** Atomically inserts a new id; false means a record already exists. */
    boolean insert(JsonObject record);
    void update(Object id, String field, JsonElement value);
    void delete(Object id);
    List<JsonObject> all();
    long count();

    static String key(JsonObject record) {
        JsonElement id = record.get("id");
        if (id == null || !id.isJsonPrimitive()) throw new IllegalArgumentException("Record requires id");
        String value = id.getAsString();
        if (value.isEmpty() || value.length() > 191) throw new IllegalArgumentException("Invalid id");
        return value;
    }
    static JsonElement field(JsonObject record, String path) {
        JsonElement current = record;
        for (String part : path.split("\\.")) {
            if (current == null || !current.isJsonObject()) return null;
            current = current.getAsJsonObject().get(part);
        }
        return current;
    }
    static void validateField(String field) {
        if (field == null || !field.matches("[A-Za-z_][A-Za-z0-9_]*") || field.equals("id") || field.equals("_id"))
            throw new IllegalArgumentException("Invalid mutable field");
    }
    default JsonObject findIgnoreCase(String field, String value) {
        if (value == null) return null;
        return all().stream().filter(record -> {
            JsonElement found = field(record, field);
            return found != null && found.isJsonPrimitive() && value.equalsIgnoreCase(found.getAsString());
        }).findFirst().orElse(null);
    }
    default List<JsonObject> findEqual(String field, String value) {
        if (value == null) return Collections.emptyList();
        return all().stream().filter(record -> {
            JsonElement found = field(record, field);
            return found != null && found.isJsonPrimitive() && value.equals(found.getAsString());
        }).collect(Collectors.toList());
    }
    static java.math.BigDecimal number(JsonObject record, String path) {
        JsonElement value = field(record, path);
        try { return value == null ? java.math.BigDecimal.ZERO : value.getAsBigDecimal(); }
        catch (RuntimeException ignored) { return java.math.BigDecimal.ZERO; }
    }
    default List<JsonObject> ranking(String field, int limit) {
        if (limit <= 0) return Collections.emptyList();
        return all().stream().sorted((a,b) -> number(b, field).compareTo(number(a, field)))
            .limit(limit).collect(Collectors.toList());
    }
}
