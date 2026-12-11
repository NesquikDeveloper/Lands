package com.minecraft.lands.arcade.pvp.user;

import com.minecraft.lands.arcade.pvp.arcade.Arcade;
import com.minecraft.lands.arcade.pvp.arcade.arena.Arena;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.arcade.route.join.Join;
import com.minecraft.lands.core.bukkit.api.sidebar.Sidebar;
import com.minecraft.lands.core.bukkit.user.UserModel;
import com.minecraft.lands.core.member.list.pvp.PvPMember;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Getter
@Setter
public class User extends UserModel {

    private final PvPMember member;

    private final Arena arena;

    private boolean isProtected = true, launcher;

    public User(PvPMember member, Arena arena, Join join) {
        super(member.getId(), join);

        this.member = member;
        this.arena = arena;
    }

    @Override
    public void handle() {
        Account account = getAccount();

        Player player = account.player();

        if (arena != null) {
            setSidebar(new Sidebar(player, Lands.getServerType().name()));

            arena.join(player);
        }
    }

    public Arcade getArcade() {
        return arena.getArcade();
    }
}
