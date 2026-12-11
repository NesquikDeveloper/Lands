package com.minecraft.lands.arcade.aquatic;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.bukkit.BukkitCore;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandHandler;
import com.minecraft.lands.core.bukkit.listener.handler.ListenerHandler;
import com.minecraft.lands.core.server.type.ServerType;

import java.util.ArrayList;

public class Aquatic extends BukkitCore {

    @Override
    public void onLoad() {
        super.onLoad();

        getLogger().info("Iniciando Water Fight...");

        saveDefaultConfig();

        Lands.setServerType(ServerType.AQUATIC);
    }

    @Override
    public void onEnable() {
        super.onEnable();

        Lands.getServerData().local().setWhitelist(true, new ArrayList<>(), new ArrayList<>());

        new BukkitCommandHandler(this).handle(Constant.SOURCE_DIR + ".arcade.aquatic.command");
        new ListenerHandler(this).handle(Constant.SOURCE_DIR + ".arcade.aquatic");

        getManager().getArcade().handle(this, Constant.SOURCE_DIR + ".arcade.aquatic.arcade.list");

        getLogger().info("Water Fight iniciado com sucesso.");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getLogger().info("Water Fight desligado com sucesso.");
    }
}
