package com.nickwhitelist;

import java.util.ArrayList;
import java.util.List;

public class WhitelistData {

    private boolean enabled;
    private List<String> players;

    public WhitelistData() {
        this.enabled = false;
        this.players = new ArrayList<>();
    }

    public WhitelistData(boolean enabled, List<String> players) {
        this.enabled = enabled;
        this.players = new ArrayList<>(players);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }
}
