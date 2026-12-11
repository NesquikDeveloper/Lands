package com.minecraft.lands.core.account.context.objects.medal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;

import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum Medal {

    NONE("Nenhuma", "", ChatColor.WHITE),
    LANDS("Lands", "L", ChatColor.GOLD),;

    private final String name, symbol;
    private final ChatColor color;

    public static Medal of(String name) {
        return Stream.of(values())
                .filter(medal -> medal.name().equalsIgnoreCase(name) || medal.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public String getColoredName() {
        return color + name;
    }

    public String getColoredSymbol() {
        return color + symbol;
    }

    public String getPermission() {
        return "medal." + name.toLowerCase();
    }
}
