package com.nickwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

public class WhitelistJoinListener implements Listener {

    private static final Component DENY_MESSAGE = Component.text(
            "Вы не в белом списке сервера.",
            NamedTextColor.RED
    );

    private final WhitelistManager whitelistManager;

    public WhitelistJoinListener(WhitelistManager whitelistManager) {
        this.whitelistManager = whitelistManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAsyncPreLogin(AsyncPlayerPreLoginEvent event) {
        if (!whitelistManager.isEnabled()) {
            return;
        }

        if (!whitelistManager.isWhitelisted(event.getName())) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_WHITELIST, DENY_MESSAGE);
        }
    }
}
