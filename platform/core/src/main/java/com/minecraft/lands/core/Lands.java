// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core;

import com.minecraft.lands.core.api.mojang.MojangApi;
import com.minecraft.lands.core.backend.data.list.api.*;
import com.minecraft.lands.core.backend.data.list.server.RouteData;
import com.minecraft.lands.core.backend.data.list.server.SeasonData;
import com.minecraft.lands.core.backend.data.list.server.ServerData;
import com.minecraft.lands.core.backend.data.list.user.AccountData;
import com.minecraft.lands.core.backend.data.list.user.arcade.list.AquaticData;
import com.minecraft.lands.core.backend.data.list.user.arcade.list.BedWarsData;
import com.minecraft.lands.core.backend.data.list.user.arcade.list.DuelsData;
import com.minecraft.lands.core.backend.data.list.user.arcade.list.PvPData;
import com.minecraft.lands.core.backend.database.DocumentStore;
import com.minecraft.lands.core.backend.database.StoreFactory;
import com.minecraft.lands.core.backend.database.redis.RedisDatabase;
import com.minecraft.lands.core.controller.list.AccountController;
import com.minecraft.lands.core.controller.list.CollectibleController;
import com.minecraft.lands.core.controller.list.MemberController;
import com.minecraft.lands.core.server.Server;
import com.minecraft.lands.core.server.type.ServerType;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;
import java.time.Instant;
import java.util.Random;
import java.util.TimeZone;
import java.util.UUID;
import java.util.logging.Logger;

public class Lands {

    @Getter
    @Setter
    private static Platform platform;

    @Getter
    @Setter
    private static Logger logger;

    @Getter
    @Setter
    private static JavaPlugin javaPlugin;

    /* Database */
    @Getter
    @Setter
    private static DocumentStore store;

    @Getter
    @Setter
    private static RedisDatabase redis;

    @Getter
    @Setter
    private static ServerData serverData;

    @Getter
    @Setter
    private static SeasonData seasonData;

    @Getter
    @Setter
    private static ReportData reportData;

    @Getter
    @Setter
    private static AccountData accountData;

    @Getter
    @Setter
    private static RouteData routeData;

    @Getter
    @Setter
    private static ClanData clanData;

    @Getter
    @Setter
    private static ArcadeData arcadeData;

    @Getter
    @Setter
    private static DuelsData duelsData;

    @Getter
    @Setter
    private static PvPData pvpData;

    @Getter
    @Setter
    private static BedWarsData bedWarsData;

    @Getter
    @Setter
    private static AquaticData aquaticData;

    @Getter
    @Setter
    private static PartyData partyData;

    @Getter
    @Setter
    private static PunishmentData punishmentData;

    @Getter
    @Setter
    private static RedirectData redirectData;

    @Getter
    @Setter
    private static ReconnectData reconnectData;

    @Getter
    @Setter
    private static SkinCacheData skinCacheData;

    @Getter
    @Setter
    private static ServerType serverType = ServerType.BUNGEE;

    @Getter
    @Setter
    private static int serverId = 0, serverPort = 25565;

    /* Controllers */
    @Getter
    private final static AccountController accountController = new AccountController();

    @Getter
    private final static MemberController memberController = new MemberController();

    @Getter
    private final static CollectibleController collectibleController = new CollectibleController();

    /* Util Variables */
    public static Gson GSON = new Gson();
    public static JsonParser PARSER = new JsonParser();

    public static Random RANDOM = new Random();

    public static MojangApi MOJANG_API = new MojangApi();

    public static Server getLocalServer() {
        return serverData.local();
    }

    public static boolean isUntouchable(UUID id) {
        return Constant.DEVELOPERS_IDS.contains(id);
    }

    public static void load(Platform platform, ServerData serverData, Logger logger) {
        logger.info("Iniciando Core...");

        /* Configure Server */
        setPlatform(platform);
        setLogger(logger);

        TimeZone.setDefault(TimeZone.getTimeZone("GMT-3"));

        /* Configure Database */
        DocumentStore store = StoreFactory.create();
        RedisDatabase redis = new RedisDatabase(true);
        setStore(store);
        setRedis(redis);
        try {
            store.load();
            redis.load();
        /* Datas */
        setServerData(serverData);
        setSeasonData(new SeasonData(store));

        setRouteData(new RouteData(redis));
        setArcadeData(new ArcadeData(redis));
        setReportData(new ReportData(redis));
        setClanData(new ClanData(store, redis));
        setPartyData(new PartyData(redis));
        setPunishmentData(new PunishmentData(store));
        setRedirectData(new RedirectData(redis));
        setReconnectData(new ReconnectData(redis));
        setSkinCacheData(new SkinCacheData(redis));

        setAccountData(new AccountData(store, redis));

        /* Arcade Datas */
        setDuelsData(new DuelsData(store, redis));
        setPvpData(new PvPData(store, redis));
        setBedWarsData(new BedWarsData(store, redis));
        setAquaticData(new AquaticData(store, redis));

        } catch (RuntimeException e) {
            try { redis.unload(); } finally { store.unload(); }
            throw e;
        }
        logger.info("Core iniciado com sucesso.");
    }

    public static void unload() {
        logger.info("Cancelando serviços...");

        try { if (serverData != null) serverData.stop(); }
        finally { try { if (store != null) store.unload(); } finally { if (redis != null) redis.unload(); } }

        logger.info("Serviços cancelados com sucesso.");
    }

    public static void scan(String title, Instant started) {
        logger.info("[Scan/" + title + "] Examined with " + Duration.between(started, Instant.now()).toMillis() + " ms!");
    }

    public static void message(String... texts) {
        for (String text : texts)
            logger.info(text);
    }
}
