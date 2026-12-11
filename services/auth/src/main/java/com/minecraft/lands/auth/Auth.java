package com.minecraft.lands.auth;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.bukkit.BukkitCore;
import com.minecraft.lands.core.bukkit.api.option.ServerOptions;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandHandler;
import com.minecraft.lands.core.bukkit.listener.handler.ListenerHandler;
import com.minecraft.lands.core.server.type.ServerType;

public class Auth extends BukkitCore {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando Auth...");

        Lands.setServerType(ServerType.AUTH);

        ServerOptions.DEFAULT_CHAT = false;
        ServerOptions.CHAT_ENABLED = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".auth.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".auth");

        getLogger().info("Auth iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getLogger().info("Auth desligado com sucesso.");
    }
}
