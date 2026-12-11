// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.bungee;

import com.minecraft.lands.core.bungee.bot.Bot;
import com.minecraft.lands.core.bungee.bot.command.structure.manager.SlashCommandManager;
import com.minecraft.lands.core.bungee.server.BungeeServer;
import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.backend.database.redis.listener.RedisListener;
import com.minecraft.lands.core.bungee.command.structure.BungeeCommandHandler;
import com.minecraft.lands.core.bungee.listener.handler.ListenerHandler;
import com.minecraft.lands.core.bungee.service.filter.BungeeLogFilter;
import com.minecraft.lands.core.bungee.service.redis.BungeeRedis;
import com.minecraft.lands.core.bungee.service.task.UpdateTask;
import com.minecraft.lands.core.server.Server;
import lombok.Getter;
import net.md_5.bungee.api.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class BungeeCore extends Plugin {

    @Getter
    private static BungeeCore instance;

    @Getter
    private Bot bot;

    @Override
    public void onLoad() {
        getLogger().info("Iniciando Bungee...");

        instance = this;

        new BungeeLogFilter().registerFilter();

        Lands.load(new BungeePlatform(this), new BungeeServer(), getLogger());

        Lands.getPartyData().clear();
        Lands.getAccountData().clearCache();
    }

    @Override
    public void onEnable() {
        Lands.getServerData().start(2024);

        new BungeeCommandHandler(this).handle(Constant.SOURCE_DIR + ".core.bungee.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".core.bungee");

        Lands.getPlatform().runAsync(() -> new RedisListener(new BungeeRedis(), Constant.REDIS_CHANNELS).load());

        getProxy().getScheduler().schedule(this, new UpdateTask(), 0, 1, TimeUnit.SECONDS);

        if (!Constant.DISCORD_BOT_TOKEN.isEmpty() && !Constant.DISCORD_SERVER_ID.isEmpty()) {
            try { this.bot = new Bot(); SlashCommandManager.handle(Constant.SOURCE_DIR + ".core.bungee.bot.command.list"); }
            catch (RuntimeException e) { getLogger().warning("Discord unavailable; Minecraft services remain enabled."); }
        }

        getLogger().info("Bungee iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        if (bot != null)
            bot.disconnect();

        Lands.getSkinCacheData().clear();

        Lands.unload();
    }
}
