// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.backend.data.list.api;

import com.minecraft.lands.core.backend.database.DocumentStore;
import com.minecraft.lands.core.backend.database.DocumentRepository;
import com.google.gson.JsonObject;
import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.punishment.Punishment;
import com.minecraft.lands.core.api.punishment.objects.enums.PunishmentCategory;
import com.minecraft.lands.core.util.list.JsonUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class PunishmentData {

    private final DocumentRepository collection;

    public PunishmentData(DocumentStore store) {
        this.collection = store.collection(Constant.STORAGE_PUNISHMENTS_COLLECTION);
    }

    public void save(Punishment punishment) {
        JsonObject document = collection.find(punishment.getId());

        if (document == null) {
            if (!collection.insert(JsonUtil.jsonTree(punishment))) return;

            Account player = Lands.getAccountData().of(punishment.getPlayer());

            if (player != null)
                player.addPunishmentToHistory(punishment);
        }
    }

    public void delete(Punishment punishment) {
        collection.delete(punishment.getId());
    }

    public synchronized void update(Punishment punishment, String field) {
        JsonObject tree = JsonUtil.jsonTree(punishment);

        JsonObject document = collection.find(punishment.getId());

        if (document != null)
            collection.update(punishment.getId(), field, tree.get(field));
    }

    public boolean has(UUID player, PunishmentCategory category) {
        return of(player, category) != null;
    }

    public Punishment of(String ip, PunishmentCategory category) {
        Punishment punishment = listAssets(category).stream()
                .filter(search -> search.getIp() != null && search.getIp().equalsIgnoreCase(ip) && search.isValid())
                .findFirst()
                .orElse(null);

        if (punishment != null && punishment.hasExpired()) {
            punishment.revoke(Constant.DEFAULT_ID, "Expirado");

            Account target = Lands.getAccountData().of(punishment.getPlayer(), false);

            if (target != null)
                target.updatePunishment(punishment);

            return null;
        }

        return punishment;
    }

    public Punishment of(UUID player, PunishmentCategory category) {
        return listAssets(category).stream()
                .filter(punishment -> punishment.getPlayer().equals(player) && punishment.isValid())
                .findFirst()
                .orElse(null);
    }

    public List<Punishment> listAssets(PunishmentCategory category) {
        return list(category).stream().filter(punishment -> punishment.isValid() && !punishment.getRevocation().isValid()).collect(Collectors.toList());
    }

    public List<Punishment> list() {
        return collection.all()
                .stream()
                .map(document -> Lands.GSON.fromJson(document, Punishment.class))
                .collect(Collectors.toList());
    }

    public List<Punishment> list(PunishmentCategory category) {
        return list().stream().filter(punishment -> punishment.getCategory().equals(category)).collect(Collectors.toList());
    }
}
