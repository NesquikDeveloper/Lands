package com.minecraft.lands.core.bungee.command.single;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.context.objects.rank.type.RankType;
import com.minecraft.lands.core.backend.data.list.server.ServerData;
import com.minecraft.lands.core.bungee.command.structure.BungeeCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.CommandSender;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.core.server.Server;
import com.minecraft.lands.core.server.payload.whitelist.ServerWhitelist;

import java.util.List;

public class WhitelistCommand implements CommandInheritor {

    private final ServerData serverData = Lands.getServerData();

    @Command(name = "whitelist", rank = RankType.MODPLUS, onlyPlayer = false)
    public void whitelist(BungeeCommandContext context) {
        CommandSender sender = context.getSender();

        List<String> subCommands = context.getSubCommands();

        String[] args = context.getArgs();

        if (args.length == 0 || !subCommands.contains(args[0].toLowerCase())) {
            String label = "/" + context.getLabel();

            sender.send("§cUso do " + label + ":",
                    "§c* " + label + " status (servidor)",
                    "§c* " + label + " add (servidor) (jogador)",
                    "§c* " + label + " remove (servidor) (jogador)",
                    "§c* " + label + " info (servidor)");
        }
    }

    @Command(name = "whitelist.info", rank = RankType.MODPLUS, onlyPlayer = false)
    public void whitelistInfo(BungeeCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sender.send("§cUso: /" + context.getCommandLabel() + " (servidor).");
            return;
        }

        Server server = serverData.findByNameAndId(args[0]);

        if (server == null) {
            sender.send("§cO servidor solicitado não foi encontrado.");
            return;
        }

        ServerWhitelist whitelist = server.getWhitelist();

        sender.send("§eInformações sobre manutenção:",
                "§7Servidor: §f" + server.getName(),
                "§7Estado: §f" + (whitelist.isEnabled() ? "Ativo" : "Inativo"),
                "§7Membros na lista: §f" + whitelist.getPlayers().size());
    }

    @Command(name = "whitelist.status", rank = RankType.MODPLUS, onlyPlayer = false)
    public void whitelistStatus(BungeeCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length == 0) {
            sender.send("§cUso: /" + context.getCommandLabel() + " (servidor).");
            return;
        }

        Server server = serverData.findByNameAndId(args[0]);

        if (server == null) {
            sender.send("§cO servidor solicitado não foi encontrado.");
            return;
        }

        ServerWhitelist whitelist = server.getWhitelist();

        whitelist.setEnabled(!whitelist.isEnabled());

        sender.send(whitelist.isEnabled()
                ? "§aA manutenção do servidor §e\"" + server.getNameAndId() + "\"§a foi ativada."
                : "§cA manutenção do servidor §e\"" + server.getNameAndId() + "\"§c foi desativada.");

        server.refresh();
    }

    @Command(name = "whitelist.add", rank = RankType.MODPLUS, onlyPlayer = false)
    public void whitelistAdd(BungeeCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length <= 1) {
            sender.send("§cUso: /" + context.getCommandLabel() + " (servidor) (jogador).");
            return;
        }

        Server server = serverData.findByNameAndId(args[0]);

        if (server == null) {
            sender.send("§cO servidor solicitado não foi encontrado.");
            return;
        }

        ServerWhitelist whitelist = server.getWhitelist();

        if (!whitelist.isEnabled()) {
            sender.send("§cO servidor solicitado não está em manutenção.");
            return;
        }

        String playerName = args[1].toLowerCase();

        if (whitelist.hasPlayer(playerName)) {
            sender.send("§cO jogador " + playerName + " já está na lista da manutenção.");
            return;
        }

        whitelist.getPlayers().add(playerName);
        server.refresh();

        sender.send("§aO jogador " + playerName + " foi adicionado na manutenção.");
    }

    @Command(name = "whitelist.remove", rank = RankType.MODPLUS, onlyPlayer = false)
    public void whitelistRemove(BungeeCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        if (args.length <= 1) {
            sender.send("§cUso: /" + context.getCommandLabel() + " (servidor) (jogador).");
            return;
        }

        Server server = serverData.findByNameAndId(args[0]);

        if (server == null) {
            sender.send("§cO servidor solicitado não foi encontrado.");
            return;
        }

        ServerWhitelist whitelist = server.getWhitelist();

        if (!whitelist.isEnabled()) {
            sender.send("§cO servidor solicitado não está em manutenção.");
            return;
        }

        String playerName = args[1].toLowerCase();

        if (!whitelist.hasPlayer(playerName)) {
            sender.send("§cO jogador " + playerName + " não está na lista da manutenção.");
            return;
        }

        whitelist.getPlayers().remove(playerName);
        server.refresh();

        sender.send("§eO jogador " + playerName + " foi removido da manutenção.");
    }
}
