package com.minecraft.lands.core.bungee.command.single;

import com.minecraft.lands.core.account.context.objects.permission.Permission;
import com.minecraft.lands.core.api.punishment.objects.enums.PunishmentCategory;
import com.minecraft.lands.core.backend.database.redis.message.types.account.AccountPunishmentsMessage;
import com.minecraft.lands.core.bungee.command.structure.BungeeCommandContext;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.account.context.objects.assignment.Assignment;
import com.minecraft.lands.core.account.context.objects.rank.Rank;
import com.minecraft.lands.core.account.context.objects.rank.info.RankInfo;
import com.minecraft.lands.core.account.context.objects.rank.type.RankType;
import com.minecraft.lands.core.api.geography.GeographyService;
import com.minecraft.lands.core.api.geography.GeographyBuilder;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.CommandSender;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.core.command.annotation.Completer;
import com.minecraft.lands.core.util.Util;
import com.minecraft.lands.core.util.list.DateUtil;
import com.minecraft.lands.core.util.list.TimeUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AccountCommand implements CommandInheritor {

    private final List<String> subCommands = Arrays.asList("rank", "golds", "permission", "punishments");

    @Completer(name = "account", subCommands = {"acc"}, rank = RankType.MODPLUS)
    public List<String> accountCompleter(BungeeCommandContext context) {
        return getPlayerNames(context);
    }

    @Command(name = "account", aliases = {"acc"}, onlyPlayer = false)
    public void account(BungeeCommandContext context) {
        CommandSender sender = context.getSender();

        String[] args = context.getArgs();

        Account staffer = context.getAccount();

        if (args.length == 0) {
            sendInfoMessage(sender, staffer);
            return;
        }

        if (sender.isPlayer() && !staffer.hasRank(RankType.MODPLUS)) {
            sender.send("§cVocê não pode ver a conta de outros jogadores.");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null) {
            sender.send(TARGET_NOT_FOUND);
            return;
        }

        if (args.length == 1) {
            sendInfoMessage(sender, target);
            return;
        }

        String label = "/" + context.getLabel();

        String search = args[1].toLowerCase();

        if (subCommands.stream().noneMatch(subCommand -> subCommand.equalsIgnoreCase(search))) {
            sender.send("§cComo usar " + label + ":");

            subCommands.forEach(subCommand -> sender.send("§c* " + label + " (jogador) " + subCommand));
            return;
        }

        switch (search) {
            case "rank": {
                if (args.length == 2) {
                    sender.send("§cComo usar " + label + " rank:",
                            "§c* " + label + " (jogador) rank set (tipo) (tempo)",
                            "§c* " + label + " (jogador) rank info");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "set": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " (jogador) rank set (tipo) (tempo).");
                            return;
                        }

                        RankType rankType = RankType.of(args[3]);

                        if (rankType == null) {
                            sender.send("§cO rank solicitado não foi encontrado.");
                            return;
                        }

                        if (sender.isPlayer() && (staffer.getRankType().equals(rankType) || !staffer.hasRank(rankType))) {
                            sender.send("§cVocê não pode atribuir ranks similares ou iguais ao seu.");
                            return;
                        }

                        if (sender.isPlayer() && !staffer.hasRank(target.getRank().getType())) {
                            sender.send("§cVocê não pode atribuir ranks para jogadores superiores.");
                            return;
                        }

                        if (target.hasAvailableRank(rankType) || target.hasOnlyRank(rankType)) {
                            sender.send("§cO jogador " + target.getName() + " já possui o rank " + rankType.getName() + ".");
                            return;
                        }

                        long expiresAt = -1L;

                        if (args.length >= 5)
                            expiresAt = TimeUtil.getTime(args[4]);

                        Rank rank = Rank.builder()
                                .type(rankType)
                                .assignment(sender.isPlayer() ? Assignment.STAFF : Assignment.CONSOLE)
                                .author(sender.getId())
                                .expiresAt(expiresAt)
                                .build();

                        target.setRank(rank);

                        sender.send("§aVocê adicionou o rank " + rankType.getName() + " na conta de " + target.getNickname() + ".");

                        log(sender, sender.getName() + " adicionou o rank " + rankType.getName() + " na conta de " + target.getNickname());
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " (jogador) rank remove (tipo).");
                            return;
                        }

                        RankType rankType = RankType.of(args[3]);

                        if (rankType == null) {
                            sender.send("§cO rank solicitado não foi encontrado.");
                            return;
                        }

                        if (rankType.equals(RankType.MEMBER)) {
                            sender.send("§cVocê não pode remover o rank " + RankType.MEMBER.getName() + " da conta de " + target.getNickname() + ".");
                            return;
                        }

                        if (!(target.hasOnlyRank(rankType) || target.hasAvailableRank(rankType))) {
                            sender.send("§cO jogador " + target.getNickname() + " não possui o rank " + rankType.getName() + ".");
                            return;
                        }

                        target.removeRank(rankType);

                        sender.send("§eO rank " + rankType.getName() + " de " + target.getNickname() + " foi removido com sucesso.");

                        break;
                    }

                    case "info": {
                        RankInfo info = target.getContext().getRankInfo();

                        Rank rank = info.getRank();
                        List<Rank> rankList = info.getAvailableRanks();

                        /* Criar mensagem de lista dos ranks */
                        StringBuilder builder = new StringBuilder();

                        builder.append("§aLista de Ranks (§f").append(rankList.size()).append("§a): ");

                        int index = 1;
                        boolean end = false;
                        for (Rank extraRank : rankList) {
                            if (index >= rankList.size()) end = true;

                            builder.append(extraRank.getColoredName()).append("§f").append(end ? "." : ", ");

                            index++;
                        }

                        if (rankList.isEmpty())
                            builder.append("§fVázio.");

                        sender.send("§aRank: " + rank.getColoredName(),
                                "§aAtribuído por: §f" + rank.getAuthorName(),
                                " §7Data de atribuição: " + DateUtil.getDate(rank.getAssignedAt()),
                                " §6§o" + rank.getAssignment().getName(),
                                builder.toString());
                        break;
                    }
                }
                break;
            }

            case "permission": {
                if (args.length == 2) {
                    sender.send("§cComo usar " + label + " permission:",
                            "§c* " + label + " (jogador) permission set (chave) (tempo)",
                            "§c* " + label + " (jogador) permission remove (chave)",
                            "§c* " + label + " (jogador) permission list");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "set": {
                        if (args.length <= 4) {
                            sender.send("§cUso: " + label + " (jogador) permission set (chave) (tempo).");
                            return;
                        }

                        String key = args[3];

                        if (target.hasPermission(key)) {
                            sender.send("§cO jogador " + target.getNickname() + " já tem essa permissão.");
                            return;
                        }

                        long expiresAt = TimeUtil.getTime(args[4]);

                        Permission permission = new Permission(key, sender.isPlayer() ? Assignment.STAFF : Assignment.CONSOLE, sender.getId(), expiresAt);

                        target.setPermission(permission);

                        sender.send("§aVocê adicionou a permissão '" + key + "' na conta de " + target.getNickname() + ".");
                        break;
                    }

                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " (jogador) permission remove (chave).");
                            return;
                        }

                        String key = args[3];

                        if (!target.hasPermission(key)) {
                            sender.send("§cO jogador " + target.getNickname() + " não tem essa permissão.");
                            return;
                        }

                        target.removePermission(key);

                        sender.send("§cVocê removeu a permissão '" + key + "' da conta de " + target.getNickname() + ".");
                        break;
                    }

                    case "list": {
                        List<Permission> list = target.getPermissions();

                        if (list.isEmpty()) {
                            sender.send("§cO jogador " + target.getNickname() + " não possui permissões.");
                            return;
                        }

                        StringBuilder builder = new StringBuilder("§aPermissões: ");


                        int index = 1;
                        boolean end = false;
                        for (Permission permission : list) {
                            if (index >= list.size()) end = true;

                            builder.append("§f").append(permission.getKey()).append(end ? "." : ", ");

                            index++;
                        }

                        sender.send(builder.toString());
                        break;
                    }
                }

                break;
            }

            case "punishments": {
                if (!sender.isPlayer()) {
                    sender.send("§cSomente jogadores podem visualizar o histórico de punições.");
                    return;
                }

                if (args.length == 2) {
                    sender.send("§cUso: " + label + " (jogador) punishments (categoria).");
                    return;
                }

                PunishmentCategory category = PunishmentCategory.of(args[2]);

                if (category == null) {
                    sender.send("§cA categoria '" + args[2] + "' não foi encontrada.");
                    return;
                }

                if (target.getPunishments(category).isEmpty()) {
                    sender.send("§cO jogador " + target.getNickname() + " não possui um histórico de " + category.getName() + "s.");
                    return;
                }

                new AccountPunishmentsMessage(sender.getId(), target.getId(), category).send();
                break;
            }

            case "golds": {
                if (args.length == 2) {
                    sender.send("§cComo usar " + label + " golds:",
                            "§c* " + label + " (jogador) golds add (valor)",
                            "§c* " + label + " (jogador) golds remove (valor)");
                    return;
                }

                switch (args[2].toLowerCase()) {
                    case "add": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " (jogador) golds add (valor).");
                            return;
                        }

                        if (!Util.isNumber(args[3])) {
                            sender.send("§cSomente números são válidos.");
                            return;
                        }

                        int value = Integer.parseInt(args[3]);

                        if (value <= 0) {
                            sender.send("§cO valor de ouros não pode ser menor ou igual a zero.");
                            return;
                        }

                        target.addGolds(value);

                        sender.send("§aVocê adicionou " + Util.formatNumber(value) + " ouros na conta de " + target.getNickname() + ".");
                        break;
                    }
                    case "remove": {
                        if (args.length == 3) {
                            sender.send("§cUso: " + label + " (jogador) golds remove (valor).");
                            return;
                        }

                        if (!Util.isNumber(args[3])) {
                            sender.send("§cSomente números são válidos.");
                            return;
                        }

                        int value = Integer.parseInt(args[3]);

                        if (value <= 0) {
                            sender.send("§cO valor de golds não pode ser menor ou igual a zero.");
                            return;
                        }

                        target.removeGolds(value);

                        sender.send("§eVocê removeu " + Util.formatNumber(target.getGolds() - value) + " golds da conta de " + target.getNickname() + ".");
                        break;
                    }
                }

                break;
            }
        }
    }

    protected void sendInfoMessage(CommandSender sender, Account account) {
        List<String> message = new ArrayList<>(Arrays.asList(
                "§aUsuário: §f" + account.getName(),
                "§aTipo: §f" + (account.isPremium() ? "Original" : "Pirata"),
                "§aPrimeira entrada: §f" + DateUtil.getDate(account.getContext().getCreatedAt()),
                "§aÚltima entrada: §f" + DateUtil.getDate(account.getContext().getLastLogin())
        ));

        for (Rank rank : account.getAvailableRanks()) {
            message.addAll(Arrays.asList(
                    "§aRank: " + rank.getColoredName(),
                    " §7Autor: " + rank.getAuthorName(),
                    " §7Atribuído em: " + DateUtil.getDate(rank.getAssignedAt())));
        }

        message.addAll(Arrays.asList(
                "§aRank: " + account.getRank().getColoredName(),
                " §7Autor: " + account.getRank().getAuthorName(),
                " §7Atribuído em: " + DateUtil.getDate(account.getRank().getAssignedAt())
        ));

        CompletableFuture.runAsync(() -> {
            GeographyBuilder geography = GeographyService.getGeography(account.getIpAddress());

            if (geography.isValid())
                message.addAll(Arrays.asList(
                        "§aLocalização:",
                        " §7País: " + geography.getCountry(),
                        " §7Estado: " + geography.getRegion(),
                        " §7Cidade: " + geography.getCity(),
                        " §7ASN: " + geography.getAsn()
                ));
        });

        sender.send(message);
    }
}
