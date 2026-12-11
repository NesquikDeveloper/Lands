package com.minecraft.lands.core.bungee.command.single;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.account.context.objects.rank.type.RankType;
import com.minecraft.lands.core.account.context.objects.route.RouteContext;
import com.minecraft.lands.core.api.redirect.Redirect;
import com.minecraft.lands.core.arcade.route.join.Join;
import com.minecraft.lands.core.bungee.command.structure.BungeeCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.core.command.annotation.Completer;
import com.minecraft.lands.core.server.type.ServerType;

import java.util.List;

public class GoCommand implements CommandInheritor {

    @Completer(name = "go", rank = RankType.TRIAL)
    public List<String> goCompleter(BungeeCommandContext context) {
        return getPlayerNames(context);
    }

    @Command(name = "go", rank = RankType.TRIAL)
    public void go(BungeeCommandContext context) {
        Account account = context.getAccount();

        String[] args = context.getArgs();

        if (args.length == 0) {
            account.send("§cUso: /" + context.getLabel() + " (jogador).");
            return;
        }

        Account target = context.getAccount(args[0]);

        if (target == null || !target.isOnline() || target.inServer(ServerType.AUTH)) {
            account.send(TARGET_NOT_FOUND);
            return;
        }

        if (account.equals(target)) {
            account.send(SAME_PLAYER);
            return;
        }

        if (target.inServer(account.getServerType())) {
            account.send("§cVocê já está no servidor de " + target.getNickname() + ".");
            return;
        }

        /* Redirecionar jogador */
        RouteContext route = RouteContext.copy(account.getId(), target.getRoute());

        if (route.isValidArcade())
            route.getArcade().setJoin(Join.VANISH);

        Lands.getRedirectData().save(new Redirect(account.getId(), target.getId(), route));

        account.redirect(route);
    }
}
