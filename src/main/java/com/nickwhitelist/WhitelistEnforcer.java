package com.nickwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.logging.Level;

public final class WhitelistEnforcer {

    private static final Component KICK_MESSAGE = Component.text(
            "Вы не в белом списке сервера.",
            NamedTextColor.RED
    );

    private final JavaPlugin plugin;
    private final WhitelistManager whitelistManager;

    public WhitelistEnforcer(JavaPlugin plugin, WhitelistManager whitelistManager) {
        this.plugin = plugin;
        this.whitelistManager = whitelistManager;
    }

    public void kickNonWhitelistedOnlinePlayers() {
        if (!whitelistManager.isEnabled()) {
            return;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!whitelistManager.isWhitelisted(player.getName())) {
                player.kick(KICK_MESSAGE);
            }
        }
    }

    public void saveAndEnforce() {
        try {
            whitelistManager.save();
            kickNonWhitelistedOnlinePlayers();
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Не удалось сохранить whitelist.json", exception);
        }
    }
}
