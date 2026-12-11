// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.auth.command;

import com.minecraft.lands.auth.user.User;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.account.context.objects.auth.state.AuthState;
import com.minecraft.lands.core.bukkit.command.structure.BukkitCommandContext;
import com.minecraft.lands.core.command.CommandInheritor;
import com.minecraft.lands.core.command.annotation.Command;
import com.minecraft.lands.core.server.type.ServerType;

public class RegisterCommand implements CommandInheritor {

    @Command(name = "register", aliases = {"registrar"})
    public void register(BukkitCommandContext context) {
        User user = (User) User.of(context.getSender().getId());

        Account account = user.getAccount();

        if (account.isAuthState(AuthState.OK)) {
            account.send("§cUtilize §e/login (senha)§c para se autenticar.");
            return;
        }

        if (!user.isLocked()) {
            account.send("§cVocê já se autenticou no servidor.");
            return;
        }

        String[] args = context.getArgs();

        if (args.length <= 1) {
            account.send("§cUtilize /" + context.getLabel() + " (senha) (confirmar-senha).");
            return;
        }

        String password = args[0], confirmPassword = args[1];

        if (!com.minecraft.lands.core.security.PasswordHasher.validNew(password)) {
            account.send("§cA senha deve conter entre 8 e 128 caracteres.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            account.send("§cAs senhas informadas não coincidem, tente novamente!");
            return;
        }

        account.setPassword(password);
        user.setLocked(false);
        account.redirectToHub();
    }
}
