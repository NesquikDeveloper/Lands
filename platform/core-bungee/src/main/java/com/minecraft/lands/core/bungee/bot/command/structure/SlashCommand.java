package com.minecraft.lands.core.bungee.bot.command.structure;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.bungee.BungeeCore;
import com.minecraft.lands.core.bungee.bot.command.structure.category.SlashCommandCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.javacord.api.interaction.SlashCommandBuilder;
import org.javacord.api.interaction.SlashCommandInteraction;
import org.javacord.api.interaction.SlashCommandOption;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

@Getter
@AllArgsConstructor
public abstract class SlashCommand {

    private final String name;
    private final String description;

    private final SlashCommandCategory category;

    private final List<SlashCommandOption> options = new ArrayList<>();

    public abstract void execute(SlashCommandInteraction interaction);

    public SlashCommandBuilder builder() {
        SlashCommandBuilder builder = new SlashCommandBuilder()
                .setName(name)
                .setDescription(description);

        options.forEach(builder::addOption);

        if (category.equals(SlashCommandCategory.GLOBAL))
            builder.createGlobal(BungeeCore.getInstance().getBot().getApi())
                    .thenAccept(command -> Lands.getLogger().info("[Slash/Global] Comando \"" + command.getName() + "\" registrado."))
                    .exceptionally(e -> {
                        Lands.getLogger().log(Level.SEVERE, "[Slash/Global/ Não foi possível rodar o comando...", e);
                        return null;
                    });
        else {

            builder.createForServer(BungeeCore.getInstance().getBot().getServer())
                    .thenAccept(command -> Lands.getLogger().info("[Slash/Server] Comando \"" + command.getName() + "\" registrado."))
                    .exceptionally(e -> {
                        Lands.getLogger().log(Level.SEVERE, "[Slash/Server/ Não foi possível rodar o comando...", e);
                        return null;
                    });
        }

        return builder;
    }
}
