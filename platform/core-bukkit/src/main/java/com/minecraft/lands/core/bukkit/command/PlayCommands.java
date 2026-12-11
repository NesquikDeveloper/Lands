package com.minecraft.lands.core.bukkit.command;

import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.CommandSender;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.core.server.type.ServerType;

public class PlayCommands implements CommandInheritor {

    @Command(name = "lobby", aliases = {"hub", "l"})
    public void hub(BukkitCommandContext context) {
        Account account = context.getAccount();

        if (account.inServer(ServerType.HUB)) {
            account.send("§cVocê já está conectado no Lobby Principal!");
            return;
        }

        ServerType server = account.getServerType();

        if (server.isLobby() && !server.equals(ServerType.HUB)) {
            account.redirect(ServerType.HUB);
            return;
        }

        account.redirect(server.getServerLobby());
    }
}
