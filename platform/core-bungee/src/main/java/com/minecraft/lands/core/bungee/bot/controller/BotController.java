// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.bungee.bot.controller;

import com.minecraft.lands.core.api.punishment.Punishment;
import com.minecraft.lands.core.arcade.category.ArcadeCategory;
import com.minecraft.lands.core.bungee.BungeeCore;
import com.minecraft.lands.core.util.list.TimeUtil;
import org.javacord.api.entity.message.embed.EmbedBuilder;
import org.javacord.api.entity.webhook.IncomingWebhook;

public class BotController {

    public static void sendPunishmentMessage(Punishment punishment) {
        String url = com.minecraft.lands.core.backend.database.StoreSettings.get("LANDS_DISCORD_PUNISHMENT_WEBHOOK", "");
        if (url.isEmpty() || BungeeCore.getInstance().getBot() == null) return;
        IncomingWebhook webhook;
        try { webhook = BungeeCore.getInstance().getBot().getWebhook(url); }
        catch (RuntimeException e) { return; }

        if (webhook != null) {
            EmbedBuilder embed = new EmbedBuilder()
                    .setTitle("\uD83D\uDCDB Dados da Punição")
                    .addField("ID", punishment.getId())
                    .addInlineField("Autor", punishment.getAuthorName())
                    .addInlineField("Jogador", punishment.getPlayerName())
                    .addInlineField("Categoria", punishment.getCategory().getName())
                    .addField("Causa", punishment.getReason().getName())
                    .addInlineField("Servidor", punishment.getServer().getName());

            if (!punishment.getArcade().equals(ArcadeCategory.NONE))
                embed.addInlineField("Modo", punishment.getArcade().getName());

            embed.addInlineField("Expira em", TimeUtil.formatTime(punishment.getExpiresAt(), TimeUtil.TimeFormat.SHORT));
            embed.addField("Motivo", "```" + punishment.getCause() + "```");

            webhook.sendMessage(embed);
        }
    }
}
