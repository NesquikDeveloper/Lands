// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.data.list.api;

import com.minecraft.lands.core.backend.database.DocumentStore;
import com.minecraft.lands.core.backend.database.DocumentRepository;
import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.context.objects.clan.request.ClanRequest;
import com.minecraft.lands.core.api.clan.Clan;
import com.minecraft.lands.core.backend.database.redis.RedisDatabase;
import com.minecraft.lands.core.util.list.JsonUtil;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ClanData {

    private final RedisDatabase redis;
    private final DocumentRepository collection;

    private final String CLAN_KEY_FORMAT = "clan:",
            CLAN_REQUEST_KEY_FORMAT = "clan-request:";

    public ClanData(DocumentStore store, RedisDatabase redis) {
        this.collection = store.collection(Constant.STORAGE_CLAN_COLLECTION);

        this.redis = redis;
    }

    public void save(Clan clan) {
        JsonObject document = collection.find(clan.getId().toString());

        if (document == null) {
            if (!collection.insert(JsonUtil.jsonTree(clan))) return;

            redis.save(CLAN_KEY_FORMAT + clan.getId().toString(), clan);
        }
    }

    public Clan of(UUID id, boolean storeInRedis) {
        Clan clan = redis.load(CLAN_KEY_FORMAT + id, Clan.class);

        if (clan == null) {
            JsonObject document = collection.find(id.toString());

            if (document != null)
                clan = Lands.GSON.fromJson(document, Clan.class);

            if (clan != null && storeInRedis)
                redis.save(CLAN_KEY_FORMAT + id, clan);
        }

        return clan;
    }

    public Clan of(UUID id) {
        return of(id, false);
    }

    public Clan getByName(String name) {
        Clan clan = listInRedis().stream().filter(search -> search.getName().equalsIgnoreCase(name)).findFirst().orElse(null);

        if (clan == null) {
            JsonObject document = collection.findIgnoreCase("name", name);

            if (document != null)
                clan = Lands.GSON.fromJson(document, Clan.class);
        }

        return clan;
    }

    public Clan getByTag(String tag) {
        Clan clan = listInRedis().stream().filter(search -> search.getTag().equalsIgnoreCase(tag)).findFirst().orElse(null);

        if (clan == null) {
            JsonObject document = collection.findIgnoreCase("tag", tag);

            if (document != null)
                clan = Lands.GSON.fromJson(document, Clan.class);
        }

        return clan;
    }

    public void update(Clan clan, String field) {
        JsonObject tree = JsonUtil.jsonTree(clan);

        JsonObject document = collection.find(clan.getId().toString());

        if (document != null) {
            collection.update(clan.getId().toString(), field, tree.get(field));

            redis.update(CLAN_KEY_FORMAT + clan.getId().toString(), clan);
        }
    }

    public void delete(Clan clan) {
        JsonObject document = collection.find(clan.getId().toString());

        if (document != null)
            collection.delete(document.get("id").getAsString());

        redis.delete(CLAN_KEY_FORMAT + clan.getId().toString());
    }

    public List<Clan> listInRedis() {
        return redis.loadAll(CLAN_KEY_FORMAT, Clan.class);
    }

    public List<Clan> list() {
        return collection.all()
                .stream()
                .map(document -> Lands.GSON.fromJson(document, Clan.class))
                .collect(Collectors.toList());
    }

    /* Clan Request */
    public List<ClanRequest> getRequests() {
        return redis.loadAll(CLAN_REQUEST_KEY_FORMAT, ClanRequest.class);
    }

    public boolean hasRequest(Clan clan, UUID receiver) {
        return getRequests().stream().anyMatch(request -> request.getId().equals(clan.getId()) && request.getReceiver().equals(receiver));
    }

    public ClanRequest getRequest(UUID author, UUID receiver) {
        return getRequests().stream().filter(request -> request.getAuthor().equals(author) && request.getReceiver().equals(receiver))
                .findFirst().orElse(null);
    }

    public void addRequest(ClanRequest request) {
        redis.save(CLAN_REQUEST_KEY_FORMAT + request.getIdentifier(), request, 300);
    }

    public void removeRequest(ClanRequest request) {
        redis.delete(CLAN_REQUEST_KEY_FORMAT + request.getIdentifier());
    }
}
