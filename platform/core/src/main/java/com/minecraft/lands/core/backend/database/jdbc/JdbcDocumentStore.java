// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database.jdbc;

import com.google.gson.*;
import com.minecraft.lands.core.backend.database.*;
import java.sql.*;
import java.util.*;

/** Portable JDBC store. Each collection gets a keyed table; revisions prevent lost field updates. */
public final class JdbcDocumentStore implements DocumentStore {
    private final String type, url, user, password;
    private final boolean sqlite;
    private volatile boolean ready;
    public JdbcDocumentStore(String type) {
        this.type = type; this.sqlite = type.equals("sqlite");
        String fallback;
        switch (type) {
            case "sqlite": fallback = "jdbc:sqlite:./lands.db"; break;
            case "mysql": fallback = "jdbc:mysql://127.0.0.1:3306/lands?connectTimeout=5000&socketTimeout=10000"; break;
            case "mariadb": fallback = "jdbc:mariadb://127.0.0.1:3306/lands?connectTimeout=5000&socketTimeout=10000"; break;
            case "postgres": case "postgresql": fallback = "jdbc:postgresql://127.0.0.1:5432/lands?connectTimeout=5&socketTimeout=10"; break;
            default: throw new IllegalArgumentException("Unsupported JDBC engine");
        }
        url = StoreSettings.get("LANDS_JDBC_URL", fallback);
        user = StoreSettings.get("LANDS_DB_USER", "lands"); password = StoreSettings.get("LANDS_DB_PASSWORD", "");
        if (!url.startsWith(fallback.substring(0, fallback.indexOf(':', 5)+1))) throw new IllegalArgumentException("JDBC URL does not match selected database type");
        if (sqlite && (url.endsWith(":memory:") || url.contains("mode=memory"))) throw new IllegalArgumentException("Use a persistent SQLite file");
    }
    private Connection open() throws SQLException {
        Connection c = sqlite ? DriverManager.getConnection(url) : DriverManager.getConnection(url, user, password);
        if (sqlite) {
            try (Statement s = c.createStatement()) { s.execute("PRAGMA busy_timeout=5000"); }
            catch (SQLException e) { c.close(); throw e; }
        }
        return c;
    }
    public void load() {
        try {
            if (sqlite) { Class.forName("org.sqlite.JDBC"); }
            else if (type.equals("mysql")) Class.forName("com.mysql.cj.jdbc.Driver");
            else if (type.equals("mariadb")) Class.forName("org.mariadb.jdbc.Driver");
            else Class.forName("org.postgresql.Driver");
            try (Connection c = open(); Statement s = c.createStatement()) {
                if (sqlite) s.execute("PRAGMA journal_mode=WAL");
                try (ResultSet r = s.executeQuery("SELECT 1")) { if (!r.next()) throw new SQLException("Health check returned no rows"); }
            }
            ready = true;
        } catch (Exception e) { throw new IllegalStateException("JDBC initialization failed (" + type + "); verify driver, URL, permissions and credentials; SQL state: " + (e instanceof SQLException ? ((SQLException)e).getSQLState() : e.getClass().getSimpleName())); }
    }
    public void unload() { ready = false; }
    public boolean isAvailable() { return ready; }
    private RuntimeException failure(SQLException e) { return new IllegalStateException("Database operation failed: SQL state " + e.getSQLState()); }
    public DocumentRepository collection(String name) {
        if (!ready) throw new IllegalStateException("JDBC store is closed");
        if (!name.matches("[a-z][a-z0-9_]{0,40}")) throw new IllegalArgumentException("Invalid collection name");
        final String table = "lands_" + name;
        boolean mysqlFamily = type.equals("mysql") || type.equals("mariadb");
        String text = mysqlFamily ? "LONGTEXT" : "TEXT";
        String keyType = mysqlFamily ? "VARCHAR(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin" : "VARCHAR(191)";
        try (Connection c = open(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS " + table + " (record_id " + keyType + " PRIMARY KEY, payload " + text + " NOT NULL, revision BIGINT NOT NULL DEFAULT 0)");
        } catch (SQLException e) { throw failure(e); }
        return new DocumentRepository() {
            private Connection connect() throws SQLException { if (!ready) throw new IllegalStateException("JDBC store is closed"); return open(); }
            private JsonObject json(String value) { return new JsonParser().parse(value).getAsJsonObject(); }
            public JsonObject find(Object id) {
                try (Connection c = connect(); PreparedStatement p = c.prepareStatement("SELECT payload FROM " + table + " WHERE record_id=?")) {
                    p.setString(1, String.valueOf(id)); try (ResultSet r = p.executeQuery()) { return r.next() ? json(r.getString(1)) : null; }
                } catch (SQLException e) { throw failure(e); }
            }
            public boolean insert(JsonObject record) {
                String key = DocumentRepository.key(record);
                try (Connection c = connect(); PreparedStatement p = c.prepareStatement("INSERT INTO " + table + " (record_id,payload,revision) VALUES (?,?,0)")) {
                    p.setString(1,key); p.setString(2,record.toString()); return p.executeUpdate() == 1;
                } catch (SQLException e) {
                    if (e.getSQLState() != null && e.getSQLState().startsWith("23") && find(key) != null) return false;
                    if (sqlite && e.getErrorCode() == 19 && find(key) != null) return false;
                    throw failure(e);
                }
            }
            public void update(Object id, String field, JsonElement value) {
                DocumentRepository.validateField(field);
                for (int attempt=0; attempt<12; attempt++) {
                    try (Connection c = connect()) {
                        JsonObject doc; long revision;
                        try (PreparedStatement p = c.prepareStatement("SELECT payload,revision FROM " + table + " WHERE record_id=?")) {
                            p.setString(1,String.valueOf(id)); try (ResultSet r = p.executeQuery()) { if (!r.next()) return; doc=json(r.getString(1)); revision=r.getLong(2); }
                        }
                        if (value == null || value.isJsonNull()) doc.remove(field); else doc.add(field,value);
                        try (PreparedStatement p = c.prepareStatement("UPDATE " + table + " SET payload=?,revision=revision+1 WHERE record_id=? AND revision=?")) {
                            p.setString(1,doc.toString()); p.setString(2,String.valueOf(id)); p.setLong(3,revision);
                            if (p.executeUpdate() == 1) return;
                        }
                    } catch (SQLException e) { throw failure(e); }
                }
                throw new IllegalStateException("Concurrent record update exceeded retry limit");
            }
            public void delete(Object id) {
                try (Connection c = connect(); PreparedStatement p=c.prepareStatement("DELETE FROM " + table + " WHERE record_id=?")) { p.setString(1,String.valueOf(id)); p.executeUpdate(); }
                catch (SQLException e) { throw failure(e); }
            }
            public List<JsonObject> all() {
                List<JsonObject> docs = new ArrayList<>();
                try (Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT payload FROM " + table)) { while (r.next()) docs.add(json(r.getString(1))); return docs; }
                catch (SQLException e) { throw failure(e); }
            }
            public long count() {
                try (Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT COUNT(*) FROM " + table)) { r.next(); return r.getLong(1); }
                catch (SQLException e) { throw failure(e); }
            }
        };
    }
}
