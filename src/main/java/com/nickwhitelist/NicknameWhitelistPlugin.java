package com.nickwhitelist;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.logging.Level;

public class NicknameWhitelistPlugin extends JavaPlugin {

    private WhitelistManager whitelistManager;
    private WhitelistEnforcer whitelistEnforcer;

    @Override
    public void onEnable() {
        whitelistManager = new WhitelistManager(this);
        whitelistEnforcer = new WhitelistEnforcer(this, whitelistManager);

        try {
            whitelistManager.load();
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Не удалось загрузить whitelist.json", exception);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getServer().getPluginManager().registerEvents(new WhitelistJoinListener(whitelistManager), this);
        registerCommands();

        getLogger().info("NicknameWhitelist включён. Игроков в белом списке: "
                + whitelistManager.getPlayers().size()
                + ", whitelist " + (whitelistManager.isEnabled() ? "включён" : "выключен") + ".");
    }

    private void registerCommands() {
        WlnCommand wlnCommand = new WlnCommand(
                new AddCommand(whitelistManager),
                new RemoveCommand(whitelistManager, whitelistEnforcer),
                new ReloadCommand(this, whitelistManager, whitelistEnforcer),
                new OnCommand(whitelistManager, whitelistEnforcer),
                new OffCommand(whitelistManager, whitelistEnforcer)
        );
        registerCommand("wln", wlnCommand);
    }

    private void registerCommand(String name, Object executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("Команда /" + name + " не зарегистрирована в plugin.yml");
            return;
        }

        if (executor instanceof org.bukkit.command.CommandExecutor commandExecutor) {
            command.setExecutor(commandExecutor);
        }

        if (executor instanceof org.bukkit.command.TabCompleter tabCompleter) {
            command.setTabCompleter(tabCompleter);
        }
    }
}
