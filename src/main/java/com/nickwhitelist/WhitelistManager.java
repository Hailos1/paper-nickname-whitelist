package com.nickwhitelist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class WhitelistManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path dataFile;

    private boolean enabled;
    private final Map<String, String> playersByLowercase = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    public WhitelistManager(JavaPlugin plugin) {
        this.dataFile = plugin.getDataFolder().toPath().resolve("whitelist.json");
    }

    public void load() throws IOException {
        if (!Files.exists(dataFile)) {
            enabled = false;
            playersByLowercase.clear();
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            WhitelistData data = GSON.fromJson(reader, WhitelistData.class);
            if (data == null) {
                data = new WhitelistData();
            }

            enabled = data.isEnabled();
            playersByLowercase.clear();

            List<String> players = data.getPlayers();
            if (players != null) {
                for (String nickname : players) {
                    addNicknameInternal(nickname);
                }
            }
        }
    }

    public void save() throws IOException {
        Files.createDirectories(dataFile.getParent());

        WhitelistData data = new WhitelistData();
        data.setEnabled(enabled);
        data.setPlayers(new ArrayList<>(getPlayers()));

        try (Writer writer = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8)) {
            GSON.toJson(data, writer);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Set<String> getPlayers() {
        return new LinkedHashSet<>(playersByLowercase.values());
    }

    public boolean isWhitelisted(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return false;
        }
        return playersByLowercase.containsKey(normalizeKey(nickname));
    }

    public boolean addPlayer(String nickname) {
        String canonical = addNicknameInternal(nickname);
        return canonical != null;
    }

    public boolean removePlayer(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return false;
        }
        return playersByLowercase.remove(normalizeKey(nickname)) != null;
    }

    private String addNicknameInternal(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return null;
        }

        String trimmed = nickname.trim();
        if (trimmed.length() > 16) {
            return null;
        }

        String key = normalizeKey(trimmed);
        if (playersByLowercase.containsKey(key)) {
            return playersByLowercase.get(key);
        }

        playersByLowercase.put(key, trimmed);
        return trimmed;
    }

    private static String normalizeKey(String nickname) {
        return nickname.trim().toLowerCase(Locale.ROOT);
    }
}
