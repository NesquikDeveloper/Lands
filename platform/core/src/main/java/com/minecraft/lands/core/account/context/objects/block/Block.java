package com.minecraft.lands.core.account.context.objects.block;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Block {

    private final UUID id;

    private final long timestamp = System.currentTimeMillis();

    public String getName() {
        Account account = Lands.getAccountData().of(id);

        return account != null ? account.getNickname() : "...";
    }
}
