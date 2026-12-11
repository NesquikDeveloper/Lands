package com.minecraft.lands.lobby.user;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.arcade.route.join.Join;
import com.minecraft.lands.core.bukkit.api.sidebar.Sidebar;
import com.minecraft.lands.core.bukkit.user.UserModel;
import com.minecraft.lands.core.member.Member;
import com.minecraft.lands.lobby.Lobby;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.UUID;

@Getter
public class User extends UserModel {

    public User(UUID id) {
        super(id, Join.PLAYER);
    }

    @Override
    public void handle() {
        Player player = getAccount().player();

        if (player != null) {
            setSidebar(new Sidebar(player, Constant.SERVER_TITLE));

            Lobby.getLoader().getArchitect().join(player);
        }
    }

    public <T extends Member> T getMember(Class<T> generic) {
        return Lands.getMemberController().of(getAccount().getId(), generic);
    }
}
