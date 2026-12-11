package com.minecraft.lands.core.bukkit.event.type.account;

import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.bukkit.event.EventHandler;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AccountClanChangeEvent extends EventHandler {
    private final Account account;
}
