package com.minecraft.lands.core.member.list.bedwars.objects.metadata.objects.share;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.member.list.bedwars.objects.menu.item.BedItem;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
public class FavoriteItemShare {

    private final static String SHARE_KEY = "bed-share:";

    private final UUID sender, receiver;

    private final List<BedItem> items;

    private final long timestamp = System.currentTimeMillis();

    public FavoriteItemShare(UUID sender, UUID receiver, List<BedItem> items) {
        this.sender = sender;
        this.receiver = receiver;

        this.items = items;

        Lands.getRedis().save(SHARE_KEY + sender + ":" + receiver, this, 60);
    }

    public static List<FavoriteItemShare> list() {
        return Lands.getRedis().loadAll(SHARE_KEY, FavoriteItemShare.class);
    }

    public static FavoriteItemShare of(UUID sender, UUID receiver) {
        return Lands.getRedis().load(SHARE_KEY + sender + ":" + receiver, FavoriteItemShare.class);
    }

    public static void remove(FavoriteItemShare share) {
        Lands.getRedis().delete(SHARE_KEY + share.getSender());
    }

    public String getSenderName() {
        Account account = Lands.getAccountData().of(sender);

        return account != null ? account.getNickname() : "...";
    }
}
