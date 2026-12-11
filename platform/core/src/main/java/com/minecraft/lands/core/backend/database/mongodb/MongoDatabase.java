// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database.mongodb;

import com.minecraft.lands.core.backend.database.*;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoWriteException;
import com.mongodb.ErrorCategory;
import com.mongodb.client.*;
import com.mongodb.client.model.*;
import com.google.gson.*;
import org.bson.Document;
import org.bson.UuidRepresentation;
import java.util.*;
import java.util.regex.Pattern;

/** Retains the original MongoDB collection names and JSON structure. */
public final class MongoDatabase implements DocumentStore {
    private final String uri, name;
    private MongoClient client;
    private com.mongodb.client.MongoDatabase database;
    public MongoDatabase(String uri, String name) { this.uri = uri; this.name = name; }
    public void load() {
        try {
            client = MongoClients.create(MongoClientSettings.builder().applyConnectionString(new ConnectionString(uri))
                .uuidRepresentation(UuidRepresentation.STANDARD).applyToClusterSettings(b -> b.serverSelectionTimeout(5, java.util.concurrent.TimeUnit.SECONDS)).build());
            database = client.getDatabase(name);
            database.runCommand(new Document("ping", 1));
        } catch (RuntimeException ex) { unload(); throw new IllegalStateException("MongoDB connection failed; check LANDS_MONGO_URI"); }
    }
    public void unload() { if (client != null) client.close(); client = null; database = null; }
    public boolean isAvailable() { return database != null; }
    public DocumentRepository collection(String name) {
        if (!isAvailable()) throw new IllegalStateException("MongoDB not loaded");
        MongoCollection<Document> c = database.getCollection(name);
        c.createIndex(Indexes.ascending("id"), new IndexOptions().unique(true));
        if (name.equals("accounts")) { c.createIndex(Indexes.ascending("name")); c.createIndex(Indexes.ascending("context.ipAddress")); }
        if (name.equals("clans")) { c.createIndex(Indexes.ascending("name")); c.createIndex(Indexes.ascending("tag")); }
        return new DocumentRepository() {
            private JsonObject json(Document d) { if (d == null) return null; d.remove("_id"); return new JsonParser().parse(d.toJson()).getAsJsonObject(); }
            private List<JsonObject> records(FindIterable<Document> iterable) {
                List<JsonObject> result = new ArrayList<>();
                for (Document d : iterable) result.add(json(d));
                return result;
            }
            private Object id(Object value) { return value instanceof UUID ? value.toString() : value; }
            public JsonObject find(Object key) { return json(c.find(Filters.eq("id", id(key))).first()); }
            public boolean insert(JsonObject record) {
                DocumentRepository.key(record);
                try { c.insertOne(Document.parse(record.toString())); return true; }
                catch (MongoWriteException ex) { if (ex.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) return false; throw ex; }
            }
            public void update(Object key, String field, JsonElement value) {
                DocumentRepository.validateField(field);
                if (value == null || value.isJsonNull()) c.updateOne(Filters.eq("id", id(key)), Updates.unset(field));
                else { Document wrapper = Document.parse("{\"value\":" + value + "}"); c.updateOne(Filters.eq("id", id(key)), Updates.set(field, wrapper.get("value"))); }
            }
            public void delete(Object key) { c.deleteOne(Filters.eq("id", id(key))); }
            public List<JsonObject> all() { return records(c.find()); }
            public long count() { return c.countDocuments(); }
            public JsonObject findIgnoreCase(String field, String value) { return value == null ? null : json(c.find(Filters.regex(field, Pattern.compile("^" + Pattern.quote(value) + "$", Pattern.CASE_INSENSITIVE))).first()); }
            public List<JsonObject> findEqual(String field, String value) { return records(c.find(Filters.eq(field, value))); }
            public List<JsonObject> ranking(String field, int limit) { return limit <= 0 ? Collections.emptyList() : records(c.find().sort(Sorts.descending(field)).limit(limit)); }
        };
    }
}
