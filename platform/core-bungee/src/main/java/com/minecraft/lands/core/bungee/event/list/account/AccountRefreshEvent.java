package com.minecraft.lands.core.bungee.event.list.account;

import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.bungee.event.EventHandler;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Field;

@Getter
@RequiredArgsConstructor
public class AccountRefreshEvent extends EventHandler {

    private final Account account;
    private final Field field;

    private final Object old, value;
}
