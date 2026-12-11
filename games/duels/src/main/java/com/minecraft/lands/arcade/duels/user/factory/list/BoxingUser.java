package com.minecraft.lands.arcade.duels.user.factory.list;

import com.minecraft.lands.core.arcade.route.join.Join;
import com.minecraft.lands.core.member.list.duels.DuelMember;
import com.minecraft.lands.arcade.duels.arcade.arena.Arena;
import com.minecraft.lands.arcade.duels.user.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoxingUser extends User {

    private int hits = 0;

    public BoxingUser(DuelMember member, Arena arena, Join join) {
        super(member, arena, join);
    }

    public boolean itWon() {
        return hits >= 100;
    }
}
