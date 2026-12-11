// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database;
import java.util.Locale;
import static com.minecraft.lands.core.backend.database.StoreSettings.get;
public final class StoreFactory {
    private StoreFactory() {}
    public static DocumentStore create() {
        String type = get("LANDS_DB_TYPE", "mongodb").toLowerCase(Locale.ROOT);
        switch (type) {
            case "mongodb": case "mongo": return new com.minecraft.lands.core.backend.database.mongodb.MongoDatabase(
                get("LANDS_MONGO_URI", "mongodb://127.0.0.1:27017/?serverSelectionTimeoutMS=5000"), get("LANDS_MONGO_DATABASE", "lands"));
            case "sqlite": case "mysql": case "postgresql": case "postgres": case "mariadb":
                return new com.minecraft.lands.core.backend.database.jdbc.JdbcDocumentStore(type);
            default: throw new IllegalArgumentException("Unsupported LANDS_DB_TYPE: " + type);
        }
    }
}
