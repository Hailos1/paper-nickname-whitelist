package com.nickwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class OnCommand implements CommandExecutor {

    private final WhitelistManager whitelistManager;
    private final WhitelistEnforcer whitelistEnforcer;

    public OnCommand(WhitelistManager whitelistManager, WhitelistEnforcer whitelistEnforcer) {
        this.whitelistManager = whitelistManager;
        this.whitelistEnforcer = whitelistEnforcer;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("whitelist.on")) {
            sender.sendMessage(Component.text("У вас нет прав на эту команду.", NamedTextColor.RED));
            return true;
        }

        if (whitelistManager.isEnabled()) {
            sender.sendMessage(Component.text("Белый список уже включён.", NamedTextColor.YELLOW));
            return true;
        }

        whitelistManager.setEnabled(true);
        whitelistEnforcer.saveAndEnforce();
        sender.sendMessage(Component.text("Белый список включён.", NamedTextColor.GREEN));
        return true;
    }
}
