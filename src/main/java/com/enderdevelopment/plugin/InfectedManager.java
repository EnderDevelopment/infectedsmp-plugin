package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which players are infected, applies the glowing / green nametag
 * visuals and persists the set across restarts in infected.yml.
 */
public final class InfectedManager {

    private static final String TEAM_NAME = "infected";

    private final Main plugin;
    private final Set<UUID> infected = ConcurrentHashMap.newKeySet();
    private final File dataFile;

    public InfectedManager(Main plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "infected.yml");
    }

    /** The plugin instance, used for scheduler tasks. */
    public Main getPlugin() {
        return plugin;
    }

    public boolean isInfected(Player player) {
        return infected.contains(player.getUniqueId());
    }

    public Set<UUID> getInfectedIds() {
        return infected;
    }

    /** Infects or cures a player, updates visuals and saves. */
    public void setInfected(Player player, boolean value) {
        if (value) {
            infected.add(player.getUniqueId());
        } else {
            infected.remove(player.getUniqueId());
        }
        applyVisuals(player);
        save();
    }

    /** Applies the glowing flag and adds the player to the green nametag team. */
    public void applyVisuals(Player player) {
        boolean value = infected.contains(player.getUniqueId());
        player.setGlowing(value);
        Team team = getTeam();
        if (value) {
            team.addEntry(player.getName());
        } else {
            team.removeEntry(player.getName());
        }
    }

    /** Re-applies visuals for every online player (used on enable). */
    public void applyAll() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            applyVisuals(p);
        }
    }

    private Team getTeam() {
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = board.getTeam(TEAM_NAME);
        if (team == null) {
            team = board.registerNewTeam(TEAM_NAME);
            team.setDisplayName("Infected");
            team.setColor(ChatColor.GREEN);
        }
        return team;
    }

    public void load() {
        infected.clear();
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        for (String id : config.getStringList("infected")) {
            try {
                infected.add(UUID.fromString(id));
            } catch (IllegalArgumentException ignored) {
                // Skip malformed entries.
            }
        }
    }

    public void save() {
        List<String> ids = new ArrayList<>();
        for (UUID id : infected) {
            ids.add(id.toString());
        }
        YamlConfiguration config = new YamlConfiguration();
        config.set("infected", ids);
        try {
            config.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save infected.yml: " + e.getMessage());
        }
    }
}
