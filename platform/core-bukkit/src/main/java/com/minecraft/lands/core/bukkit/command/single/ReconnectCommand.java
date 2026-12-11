package com.minecraft.lands.core.bukkit.command.single;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.api.reconnect.Reconnect;
import com.minecraft.lands.core.backend.database.redis.message.types.route.arcade.ArenaSearchMessage;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;

public class ReconnectCommand implements CommandInheritor {

    @Command(name = "reconectar", aliases = {"retornar", "reconnect"})
    public void reconnect(BukkitCommandContext context) {
        Account account = context.getAccount();

        Reconnect reconnect = Lands.getReconnectData().of(account.getId());

        if (reconnect == null) {
            account.send("§cNão há jogos em andamento.");
            return;
        }

        new ArenaSearchMessage(account.getId(), reconnect.getRoute()).send();
    }
}
