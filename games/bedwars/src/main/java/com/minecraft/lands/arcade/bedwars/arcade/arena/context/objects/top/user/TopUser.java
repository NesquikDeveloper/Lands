package com.minecraft.lands.arcade.bedwars.arcade.arena.context.objects.top.user;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class TopUser {

    private final UUID id;
    private int value;

    public Account getAccount() {
        return Lands.getAccountData().of(id);
    }
}
