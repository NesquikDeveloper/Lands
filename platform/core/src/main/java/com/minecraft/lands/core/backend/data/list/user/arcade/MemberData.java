// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.data.list.user.arcade;

import com.minecraft.lands.core.backend.database.DocumentStore;
import com.minecraft.lands.core.backend.database.DocumentRepository;
import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.backend.database.redis.RedisDatabase;
import com.minecraft.lands.core.controller.list.MemberController;
import com.minecraft.lands.core.member.Member;
import com.minecraft.lands.core.util.list.JsonUtil;
import com.google.gson.JsonObject;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

public class MemberData<T extends Member> {

    private final DocumentRepository collection;
    private final RedisDatabase redis;

    private final MemberController controller;

    private final Type type;
    private final Class<T> generic;

    private final String MEMBER_KEY_FORMAT;

    protected final static List<String> MEMBER_COLLECTIONS_NAMES = Arrays.asList(
            Constant.STORAGE_MEMBER_DUELS_COLLECTION, Constant.STORAGE_MEMBER_BEDWARS_COLLECTION, Constant.STORAGE_MEMBER_PVP_COLLECTION);

    @SuppressWarnings("unchecked")
    public MemberData(DocumentStore store, RedisDatabase redis, String collectionName) {
        this.collection = store.collection(collectionName);

        this.redis = redis;
        this.controller = Lands.getMemberController();

        this.type = ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
        this.generic = (Class<T>) type;

        MEMBER_KEY_FORMAT = "member:" + collectionName + ":";
    }

    public static List<Member> listAll(UUID id) {
        List<Member> members = new ArrayList<>();
        Member[] entries = {Lands.getDuelsData().of(id), Lands.getBedWarsData().of(id), Lands.getPvpData().of(id), Lands.getAquaticData().of(id)};
        for (Member member : entries) if (member != null) members.add(member);
        return members;
    }

    public T save(T member) {
        JsonObject document = collection.find(member.getId().toString());

        if (document == null) {
            if (!collection.insert(JsonUtil.jsonTree(member))) return Lands.GSON.fromJson(collection.find(member.getId().toString()), type);

            redis.save(MEMBER_KEY_FORMAT + member.getId(), member);

            controller.save(member);
        } else
            member = Lands.GSON.fromJson(document, type);

        return member;
    }

    public T of(UUID id, boolean storeInRedis) {
        Member member = controller.of(id, generic);

        if (member == null) {
            member = redis.load(MEMBER_KEY_FORMAT + id, generic);

            if (member == null) {
                JsonObject document = collection.find(id.toString());

                if (document != null)
                    member = Lands.GSON.fromJson(document, generic);
            }
        }

        if (storeInRedis && member != null)
            redis.save(MEMBER_KEY_FORMAT + member.getId(), member);

        return generic.cast(member);
    }

    public T of(UUID id) {
        return of(id, false);
    }

    public synchronized void update(T member, String field) {
        try {
            JsonObject tree = JsonUtil.jsonTree(member);

            JsonObject data = collection.find(member.getId().toString());

            if (data != null) {
                collection.update(member.getId().toString(), field, tree.get(field));

                redis.update(MEMBER_KEY_FORMAT + member.getId().toString(), member);
            }

        } catch (Exception e) {
            e.printStackTrace();

            Lands.getLogger().severe("[Member-Update] Não foi possível atualizar o campo \"" + field + "\" no membro de " + member.getName() + "!");
            throw e;
        }
    }

    public void startExpiration(UUID id) {
        controller.remove(id, generic);

        redis.cache(MEMBER_KEY_FORMAT + id, 300);
    }

    public void cancelExpiration(UUID id) {
        redis.persist(MEMBER_KEY_FORMAT + id);
    }

    public List<T> list() {
        return collection.all()
                .stream()
                .map(document -> Lands.GSON.fromJson(document, generic))
                .collect(Collectors.toList());
    }

    public Collection<T> ranking(String field, int limit) {
        return collection.ranking(field, limit * 2)
                .stream()
                .map(document -> Lands.GSON.fromJson(document, generic))
                .collect(Collectors.toList());
    }
}
