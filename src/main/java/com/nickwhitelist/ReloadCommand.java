package com.nickwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.logging.Level;

public class ReloadCommand implements CommandExecutor {

    private final NicknameWhitelistPlugin plugin;
    private final WhitelistManager whitelistManager;
    private final WhitelistEnforcer whitelistEnforcer;

    public ReloadCommand(NicknameWhitelistPlugin plugin, WhitelistManager whitelistManager,
                         WhitelistEnforcer whitelistEnforcer) {
        this.plugin = plugin;
        this.whitelistManager = whitelistManager;
        this.whitelistEnforcer = whitelistEnforcer;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("whitelist.reload")) {
            sender.sendMessage(Component.text("У вас нет прав на эту команду.", NamedTextColor.RED));
            return true;
        }

        try {
            whitelistManager.load();
            whitelistEnforcer.kickNonWhitelistedOnlinePlayers();
            sender.sendMessage(Component.text(
                    "Белый список перезагружен. Игроков: " + whitelistManager.getPlayers().size()
                            + ", включён: " + (whitelistManager.isEnabled() ? "да" : "нет") + ".",
                    NamedTextColor.GREEN
            ));
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Не удалось перезагрузить whitelist.json", exception);
            sender.sendMessage(Component.text("Ошибка при перезагрузке whitelist.json.", NamedTextColor.RED));
        }

        return true;
    }
}
