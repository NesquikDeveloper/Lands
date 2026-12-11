package com.minecraft.lands.core.api.redirect;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.account.context.objects.route.RouteContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class Redirect {

    private final UUID sender, target;
    private final RouteContext route;

    private final long createdAt = System.currentTimeMillis();

    public String getTargetName() {
        Account target = Lands.getAccountData().of(this.target);

        return target != null ? target.getNickname() : "Ninguém";
    }
}
