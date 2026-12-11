// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.data.list.user;

import com.minecraft.lands.core.backend.database.DocumentStore;
import com.minecraft.lands.core.backend.database.DocumentRepository;
import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.backend.data.template.UserTemplate;
import com.minecraft.lands.core.backend.database.redis.RedisDatabase;
import com.minecraft.lands.core.backend.database.redis.message.types.account.AccountUpdateMessage;
import com.minecraft.lands.core.controller.list.AccountController;
import com.minecraft.lands.core.util.list.JsonUtil;
import com.google.gson.JsonObject;

import java.util.*;
import java.util.stream.Collectors;

public class AccountData implements UserTemplate<Account> {

    private final DocumentRepository collection;
    private final RedisDatabase redis;

    private final AccountController controller;

    private final String ACCOUNT_KEY_FORMAT = "account:";

    public AccountData(DocumentStore store, RedisDatabase redis) {
        this.collection = store.collection(Constant.STORAGE_ACCOUNTS_COLLECTION);

        this.redis = redis;
        this.controller = Lands.getAccountController();
    }

    @Override
    public Account save(Account account) {
        JsonObject data = collection.find(account.getId().toString());

        if (data == null) {
            if (!collection.insert(JsonUtil.jsonTree(account))) return Lands.GSON.fromJson(collection.find(account.getId().toString()), Account.class);

            redis.save(ACCOUNT_KEY_FORMAT + account.getId().toString(), account);
            controller.save(account);
        } else
            account = Lands.GSON.fromJson(data, Account.class);

        return account;
    }

    @Override
    public void delete(Account account) {
        JsonObject data = collection.find(account.getId().toString());

        if (data != null) {
            collection.delete(data.get("id").getAsString());

            redis.delete(ACCOUNT_KEY_FORMAT + account.getId().toString());
            controller.remove(account.getId());
        }
    }

    public void clearCache() {
        controller.getCache().clear();

        redis.removeAll(ACCOUNT_KEY_FORMAT);
    }

    @Override
    public void update(Account account, String field) {
        try {
            JsonObject tree = JsonUtil.jsonTree(account);

            JsonObject data = collection.find(account.getId().toString());

            if (data != null) {
                collection.update(account.getId().toString(), field, tree.get(field));

                redis.update(ACCOUNT_KEY_FORMAT + account.getId().toString(), account);

                new AccountUpdateMessage(account, field, tree.get(field)).send();
            } else
                throw new IllegalStateException("Account not found for update: " + account.getId());
        } catch (Exception e) {
            e.printStackTrace();

            Lands.getLogger().severe("[Account-Update] Não foi possível atualizar o campo \"" + field + "\" na conta de " + account.getName() + "!");
            throw e;
        }
    }

    @Override
    public void startExpiration(Account account) {
        controller.remove(account.getId());

        redis.cache(ACCOUNT_KEY_FORMAT + account.getId(), 80);
    }

    public void removeCache(Account account) {
        controller.remove(account.getId());

        redis.delete(ACCOUNT_KEY_FORMAT + account.getId());
    }

    @Override
    public void cancelExpiration(Account account) {
        redis.persist(ACCOUNT_KEY_FORMAT + account.getId());
    }

    @Override
    public Account of(UUID id, boolean storeInRedis) {
        Account account = controller.of(id);

        if (account == null) {
            account = redis.load(ACCOUNT_KEY_FORMAT + id, Account.class);

            if (account == null) {
                JsonObject document = collection.find(id.toString());

                if (document != null)
                    account = Lands.GSON.fromJson(document, Account.class);
            }
        }

        if (storeInRedis && account != null)
            redis.save(ACCOUNT_KEY_FORMAT + account.getId(), account);

        return account;
    }

    @Override
    public Account of(String name) {
        Account account = controller.of(name);

        if (account == null) {
            JsonObject document = collection.findIgnoreCase("name", name);

            if (document != null)
                account = Lands.GSON.fromJson(document, Account.class);
        }

        return account;
    }

    public List<Account> getAlts(String ipAddress) {
        return collection.findEqual("context.ipAddress", ipAddress)
                .stream().map(document -> Lands.GSON.fromJson(document, Account.class))
                .collect(Collectors.toList());
    }

    public boolean isExceededAccountLimit(String name, String ipAddress) {
        final int altSize = getAlts(ipAddress).size(),
                accountLimit = 3;

        JsonObject document = collection.findIgnoreCase("name", name);

        return document == null && altSize >= accountLimit;
    }

    @Override
    public List<Account> list() {
        return collection.all()
                .stream().map(document -> Lands.GSON.fromJson(document, Account.class))
                .collect(Collectors.toList());
    }

    @Override
    public Collection<Account> ranking(String field, int limit) {
        return collection.ranking(field, limit * 2)
                .stream().map(document -> Lands.GSON.fromJson(document, Account.class))
                .collect(Collectors.toList());
    }
}
