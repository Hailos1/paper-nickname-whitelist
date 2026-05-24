package com.nickwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AddCommand implements CommandExecutor, TabCompleter {

    private final WhitelistManager whitelistManager;

    public AddCommand(WhitelistManager whitelistManager) {
        this.whitelistManager = whitelistManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("whitelist.add")) {
            sender.sendMessage(Component.text("У вас нет прав на эту команду.", NamedTextColor.RED));
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(Component.text("Использование: /wln add <ник>", NamedTextColor.YELLOW));
            return true;
        }

        String nickname = args[0].trim();
        if (nickname.isBlank() || nickname.length() > 16) {
            sender.sendMessage(Component.text("Некорректный ник. Длина должна быть от 1 до 16 символов.", NamedTextColor.RED));
            return true;
        }

        if (whitelistManager.isWhitelisted(nickname)) {
            sender.sendMessage(Component.text("Игрок " + nickname + " уже в белом списке.", NamedTextColor.YELLOW));
            return true;
        }

        if (!whitelistManager.addPlayer(nickname)) {
            sender.sendMessage(Component.text("Не удалось добавить игрока в белый список.", NamedTextColor.RED));
            return true;
        }

        try {
            whitelistManager.save();
            sender.sendMessage(Component.text("Игрок " + nickname + " добавлен в белый список.", NamedTextColor.GREEN));
        } catch (IOException exception) {
            sender.sendMessage(Component.text("Игрок добавлен, но не удалось сохранить whitelist.json.", NamedTextColor.RED));
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("whitelist.add") || args.length != 1) {
            return Collections.emptyList();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        return whitelistManager.getPlayers().stream()
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
