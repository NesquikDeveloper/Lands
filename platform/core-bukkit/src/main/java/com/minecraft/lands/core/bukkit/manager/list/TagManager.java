package com.minecraft.lands.core.bukkit.manager.list;

import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.account.Account;
import com.minecraft.lands.core.account.context.objects.tag.Tag;
import com.minecraft.lands.core.account.context.objects.tag.prefix.TagPrefix;
import com.minecraft.lands.core.bukkit.user.UserModel;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TagManager {

    public static List<Tag> getAvailableTags(Account account) {
        return Arrays.stream(Tag.values())
                .filter(account::hasTag)
                .collect(Collectors.toList());
    }

    protected static TextComponent create(Account account, Tag tag, boolean end) {
        TextComponent message = new TextComponent(tag.getColoredName());

        message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(
                "§7Prévia:"
                        + "\n§8> " + tag.getByPrefix(account.getTagPrefix()) + account.getNickname()
                        + "\n\n" + (account.isUsingTag(tag) ? "§cJá selecionada." : "§eClique para escolher.")
        )));

        message.addExtra("§r" + (end ? "." : ", "));

        message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tag " + tag.getName().toLowerCase()));

        return message;
    }

    public static void sendTags(Account account) {
        List<Tag> tags = getAvailableTags(account);

        TextComponent message = new TextComponent("§aSuas tags: ");

        boolean end = false;

        int index = 1;
        for (Tag tag : tags) {
            if (index >= tags.size())
                end = true;

            message.addExtra(create(account, tag, end));
            index++;
        }

        message.addExtra(new TextComponent("§r"));

        account.send(message);
    }

    public static void updateTag(Account account) {
        updateTag(account, UserModel.has(account.getId()) ? UserModel.of(account.getId()).getTag() : account.getTag());
    }

    public static void updateTag(Player player) {
        Account account = Lands.getAccountController().of(player.getUniqueId());

        if (account != null)
            updateTag(account);
    }

    public static void updateTag(Account account, Tag tag) {
        Player player = account.player();

        if (tag == null) tag = Tag.MEMBER;

        String order = "tag:" + tag.getOrder() + ":" + player.getEntityId();

        String prefix = getAdjustedPrefix(account.getTagPrefix(), tag);
        String suffix = !account.isUsingFake() ? (account.hasClan() && account.getToggle().isAllowClanTag() ? " §8[" + account.getClanTag() + "]" : "") : "";

        // Limpar equipes antigas do jogador
        for (Team old : player.getScoreboard().getTeams()) {
            if (old.getName().startsWith("tag:") && old.hasEntry(player.getName())) {
                old.unregister();
            }
        }

        Team team = createTeamIfNotExists(order, player, player.getName(), prefix, suffix);
        Scoreboard scoreboard = team.getScoreboard();

        player.setDisplayName(team.getPrefix() + player.getName() + team.getSuffix());
        player.setScoreboard(scoreboard);

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.equals(player)) continue;

            // Exibe a tag do jogador `player` para `onlinePlayer`
            applyTagForViewer(player, onlinePlayer, tag);

            // Exibe a tag do `onlinePlayer` para o `player`
            Tag onlineTag = UserModel.of(onlinePlayer.getUniqueId()).getTag();

            applyTagForViewer(onlinePlayer, player, onlineTag);
        }
    }

    private static void applyTagForViewer(Player player, Player viewer, Tag tag) {
        UserModel viewerModel = UserModel.of(viewer.getUniqueId());
        if (viewerModel == null) return;

        Account viewerAccount = viewerModel.getAccount();

        // Definindo o prefixo do viewer com base no TagPrefix do visualizador
        TagPrefix viewerPrefixType = viewerAccount.getTagPrefix();
        String viewerPrefix = getAdjustedPrefix(viewerPrefixType, tag);

        // Verifica a própria tag de clã do viewer
        String viewerClanTag = !viewerAccount.isUsingFake() ? (viewerAccount.hasClan() && viewerAccount.getToggle().isAllowClanTag()
                ? " §8[" + viewerAccount.getClanTag() + "]"
                : "") : "";

        // Verifica a tag de clã do player
        Account playerAccount = Lands.getAccountController().of(player.getUniqueId());
        String playerClanTag = playerAccount != null && !playerAccount.isUsingFake() ? (playerAccount.hasClan() && playerAccount.getToggle().isAllowClanTag()
                ? " §8[" + playerAccount.getClanTag() + "]"
                : "") : "";

        // Gerar ordem para o time específico do visualizador
        String viewerOrder = "tag:" + tag.getOrder() + ":" + player.getEntityId();

        // Removendo times antigos para o visualizador
        for (Team old : viewer.getScoreboard().getTeams()) {
            if (old.getName().startsWith("tag:") && old.hasEntry(player.getName())) {
                old.unregister();
            }
        }

        // Criando ou obtendo a equipe com a tag ajustada para o visualizador, com a tag de clã do player
        Team viewerTeam = createTeamIfNotExists(viewerOrder, viewer, player.getName(), viewerPrefix, playerClanTag);

        // Adicionando o jogador (player) à equipe com a visualização do viewer
        viewerTeam.addEntry(player.getName());

        // Adicionando a própria tag de clã do viewer
        viewer.setDisplayName(viewerPrefix + viewer.getName() + viewerClanTag);
    }

    private static Team createTeamIfNotExists(String order, Player player, String entry, String prefix, String suffix) {
        Scoreboard scoreboard = player.getScoreboard();

        if (scoreboard == null || scoreboard.equals(Bukkit.getScoreboardManager().getMainScoreboard()))
            scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        Team team = scoreboard.getTeam(order);
        if (team == null) team = scoreboard.registerNewTeam(order);

        team.setCanSeeFriendlyInvisibles(false);
        team.setPrefix(prefix);
        team.setSuffix(suffix);

        if (!team.hasEntry(entry))
            team.addEntry(entry);

        return team;
    }

    private static String getAdjustedPrefix(TagPrefix prefixType, Tag tag) {
        String prefix = tag.getByPrefix(prefixType);

        if (prefix.length() > 16)
            prefix = prefix.substring(0, 16);

        return prefix;
    }

    public static void removeTag(Player player) {
        player.setDisplayName(player.getName());
        player.setPlayerListName(player.getName());

        player.getScoreboard().getTeams().stream()
                .filter(team -> team.getName().startsWith("tag:"))
                .forEach(Team::unregister);

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.equals(player) || onlinePlayer.getScoreboard().equals(Bukkit.getScoreboardManager().getMainScoreboard()))
                continue;

            onlinePlayer.getScoreboard().getTeams().forEach(team -> removeEntries(team, player.getName()));
        }
    }

    private static void removeEntries(Team team, String entry) {
        if (team.getName().startsWith("tag:")) {
            team.removeEntry(entry);

            if (team.getEntries().isEmpty())
                team.unregister();
        }
    }
}