// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database;

/** Persistent storage; Redis remains a separate network transport/cache. */
public interface DocumentStore extends Database {
    DocumentRepository collection(String name);
}
