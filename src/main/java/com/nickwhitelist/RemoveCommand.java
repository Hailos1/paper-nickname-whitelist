package com.nickwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class RemoveCommand implements CommandExecutor, TabCompleter {

    private final WhitelistManager whitelistManager;
    private final WhitelistEnforcer whitelistEnforcer;

    public RemoveCommand(WhitelistManager whitelistManager, WhitelistEnforcer whitelistEnforcer) {
        this.whitelistManager = whitelistManager;
        this.whitelistEnforcer = whitelistEnforcer;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("whitelist.remove")) {
            sender.sendMessage(Component.text("У вас нет прав на эту команду.", NamedTextColor.RED));
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(Component.text("Использование: /wln remove <ник>", NamedTextColor.YELLOW));
            return true;
        }

        String nickname = args[0].trim();
        if (!whitelistManager.removePlayer(nickname)) {
            sender.sendMessage(Component.text("Игрок " + nickname + " не найден в белом списке.", NamedTextColor.YELLOW));
            return true;
        }

        whitelistEnforcer.saveAndEnforce();
        sender.sendMessage(Component.text("Игрок " + nickname + " удалён из белого списка.", NamedTextColor.GREEN));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("whitelist.remove") || args.length != 1) {
            return Collections.emptyList();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        return whitelistManager.getPlayers().stream()
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
