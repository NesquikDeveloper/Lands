package com.minecraft.lands.core.account.context.objects.friend;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.account.context.objects.friend.toggle.FriendToggle;
import com.minecraft.lands.core.account.context.objects.friend.type.FriendType;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class Friend {

    private final UUID id;

    private FriendType type;
    private FriendToggle toggle;

    private final long startedAt;

    public Friend(Account account) {
        this.id = account.getId();

        this.type = FriendType.DEFAULT;
        this.toggle = new FriendToggle();

        this.startedAt = System.currentTimeMillis();
    }

    public boolean isValid() {
        return Lands.getAccountData().of(id) != null;
    }

    public String getName() {
        Account account = Lands.getAccountData().of(id);

        return isValid() ? account.getNickname() : "...";
    }
}
