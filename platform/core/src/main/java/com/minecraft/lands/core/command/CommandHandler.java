package com.minecraft.lands.core.command;

public interface CommandHandler {

    void handle(String path);

    void registerInheritor(CommandInheritor inheritor);
}
