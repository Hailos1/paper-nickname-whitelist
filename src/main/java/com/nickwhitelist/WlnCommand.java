package com.nickwhitelist;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class WlnCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("add", "remove", "reload", "on", "off");

    private final AddCommand addCommand;
    private final RemoveCommand removeCommand;
    private final ReloadCommand reloadCommand;
    private final OnCommand onCommand;
    private final OffCommand offCommand;

    public WlnCommand(AddCommand addCommand, RemoveCommand removeCommand, ReloadCommand reloadCommand,
                      OnCommand onCommand, OffCommand offCommand) {
        this.addCommand = addCommand;
        this.removeCommand = removeCommand;
        this.reloadCommand = reloadCommand;
        this.onCommand = onCommand;
        this.offCommand = offCommand;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Component.text(
                    "Использование: /wln <add|remove|reload|on|off> [ник]",
                    NamedTextColor.YELLOW
            ));
            return true;
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        String[] subArgs = subArgs(args);

        return switch (subcommand) {
            case "add" -> addCommand.onCommand(sender, command, label, subArgs);
            case "remove" -> removeCommand.onCommand(sender, command, label, subArgs);
            case "reload" -> reloadCommand.onCommand(sender, command, label, subArgs);
            case "on" -> onCommand.onCommand(sender, command, label, subArgs);
            case "off" -> offCommand.onCommand(sender, command, label, subArgs);
            default -> {
                sender.sendMessage(Component.text(
                        "Неизвестная подкоманда. Использование: /wln <add|remove|reload|on|off> [ник]",
                        NamedTextColor.YELLOW
                ));
                yield true;
            }
        };
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            List<String> completions = new ArrayList<>();
            for (String subcommand : SUBCOMMANDS) {
                if (subcommand.startsWith(prefix) && hasSubcommandPermission(sender, subcommand)) {
                    completions.add(subcommand);
                }
            }
            return completions;
        }

        if (args.length >= 2) {
            String subcommand = args[0].toLowerCase(Locale.ROOT);
            String[] subArgs = subArgs(args);
            return switch (subcommand) {
                case "add" -> addCommand.onTabComplete(sender, command, alias, subArgs);
                case "remove" -> removeCommand.onTabComplete(sender, command, alias, subArgs);
                default -> Collections.emptyList();
            };
        }

        return Collections.emptyList();
    }

    private static String[] subArgs(String[] args) {
        if (args.length <= 1) {
            return new String[0];
        }
        String[] subArgs = new String[args.length - 1];
        System.arraycopy(args, 1, subArgs, 0, subArgs.length);
        return subArgs;
    }

    private static boolean hasSubcommandPermission(CommandSender sender, String subcommand) {
        return switch (subcommand) {
            case "add" -> sender.hasPermission("whitelist.add");
            case "remove" -> sender.hasPermission("whitelist.remove");
            case "reload" -> sender.hasPermission("whitelist.reload");
            case "on" -> sender.hasPermission("whitelist.on");
            case "off" -> sender.hasPermission("whitelist.off");
            default -> false;
        };
    }
}
