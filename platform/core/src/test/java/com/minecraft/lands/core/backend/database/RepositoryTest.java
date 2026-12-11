// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.database;
import com.google.gson.*;
import com.minecraft.lands.core.backend.database.jdbc.JdbcDocumentStore;
import com.minecraft.lands.core.security.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
class RepositoryTest {
    @TempDir Path temp;
    @Test void sqliteRoundTrip() {
        System.setProperty("LANDS_JDBC_URL", "jdbc:sqlite:"+temp.resolve("test.db"));
        JdbcDocumentStore store = new JdbcDocumentStore("sqlite");
        try {
            store.load(); DocumentRepository repo=store.collection("accounts");
            JsonObject row=new JsonParser().parse("{\"id\":\"abc\",\"name\":\"Player\",\"score\":4}").getAsJsonObject();
            assertTrue(repo.insert(row)); assertFalse(repo.insert(row));
            assertEquals("abc",repo.findIgnoreCase("name","PLAYER").get("id").getAsString());
            repo.update("abc","score",new JsonPrimitive(9)); assertEquals(9,repo.find("abc").get("score").getAsInt());
            assertEquals(1,repo.count()); store.unload(); store.load(); repo=store.collection("accounts");
            assertEquals(9,repo.find("abc").get("score").getAsInt()); repo.delete("abc"); assertNull(repo.find("abc"));
        } finally { store.unload(); System.clearProperty("LANDS_JDBC_URL"); }
    }
    @Test void passwords() {
        String a=PasswordHasher.hash("long-password"), b=PasswordHasher.hash("long-password");
        assertNotEquals(a,b); assertTrue(PasswordHasher.verify("long-password",a)); assertFalse(PasswordHasher.verify("wrong",a));
        assertTrue(PasswordHasher.verify("old","old")); assertFalse(PasswordHasher.verify("", ""));
    }
}
