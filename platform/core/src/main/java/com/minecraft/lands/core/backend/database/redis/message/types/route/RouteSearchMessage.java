package com.minecraft.lands.core.backend.database.redis.message.types.route;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.account.context.objects.route.RouteContext;
import com.minecraft.lands.core.backend.database.redis.message.RedisMessage;
import lombok.Getter;

@Getter
public class RouteSearchMessage extends RedisMessage {

    private final Account account;
    private final RouteContext route;

    public RouteSearchMessage(Account account, RouteContext route) {
        super(Constant.REDIS_ROUTE_SEARCH_CHANNEL);

        this.account = account;
        this.route = route;
    }
}
