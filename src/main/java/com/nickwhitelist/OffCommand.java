package com.nickwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class OffCommand implements CommandExecutor {

    private final WhitelistManager whitelistManager;
    private final WhitelistEnforcer whitelistEnforcer;

    public OffCommand(WhitelistManager whitelistManager, WhitelistEnforcer whitelistEnforcer) {
        this.whitelistManager = whitelistManager;
        this.whitelistEnforcer = whitelistEnforcer;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("whitelist.off")) {
            sender.sendMessage(Component.text("У вас нет прав на эту команду.", NamedTextColor.RED));
            return true;
        }

        if (!whitelistManager.isEnabled()) {
            sender.sendMessage(Component.text("Белый список уже выключен.", NamedTextColor.YELLOW));
            return true;
        }

        whitelistManager.setEnabled(false);
        whitelistEnforcer.saveAndEnforce();
        sender.sendMessage(Component.text("Белый список выключен.", NamedTextColor.GREEN));
        return true;
    }
}
