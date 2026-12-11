package com.minecraft.lands.core.backend.database.redis.message.types.account;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.backend.database.redis.message.RedisMessage;
import lombok.Getter;

@Getter
public class AccountSkinResetMessage extends RedisMessage {

    private final Account account;

    public AccountSkinResetMessage(Account account) {
        super(Constant.REDIS_ACCOUNT_SKIN_RESET_CHANNEL);

        this.account = account;
    }
}
