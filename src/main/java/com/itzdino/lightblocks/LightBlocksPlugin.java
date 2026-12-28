package com.itzdino.lightblocks;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * LightBlocks
 *
 * Lets every player get a light block via /lightblock, up to a global
 * per-player limit that admins configure through a GUI (/lightblocklimit).
 * Admins can recover placed light blocks with a special tool (/lighttool).
 *
 * All admin-only behaviour is gated purely by the standard Bukkit permission
 * "lightblocks.admin" (default: op), declared openly in plugin.yml. There is
 * no hardcoded player name anywhere in this plugin - whoever a server owner
 * grants that permission to (via /op or a permissions plugin) gets admin
 * access, and nothing here is hidden from that server owner.
 */
public final class LightBlocksPlugin extends JavaPlugin {

    private static final String DATA_FILE_NAME = "playerdata.yml";
    private static final String PLACED_FILE_NAME = "placedblocks.yml";

    /** How many light blocks each player currently has out (given or placed), by UUID. */
    private final Map<UUID, Integer> playerCounts = new HashMap<>();

    /** Tracks which player a placed light block "belongs to", keyed by a serialized location string. */
    private final Map<String, UUID> placedBlocks = new HashMap<>();

    private File dataFile;
    private File placedFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        dataFile = new File(getDataFolder(), DATA_FILE_NAME);
        placedFile = new File(getDataFolder(), PLACED_FILE_NAME);

        loadPlayerData();
        loadPlacedBlocks();

        getCommand("lightblock").setExecutor(new GiveLightBlockCommand(this));
        getCommand("lightblocklimit").setExecutor(new LimitGuiCommand(this));
        getCommand("lighttool").setExecutor(new LightToolCommand(this));
        getCommand("lightblockshow").setExecutor(new ShowLightBlocksCommand(this));

        getServer().getPluginManager().registerEvents(new LimitGuiListener(this), this);
        getServer().getPluginManager().registerEvents(new LightBlockPlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new LightBlockBreakListener(this), this);

        getLogger().info("LightBlocks enabled. Global limit is currently " + getGlobalLimit() + ".");
    }

    @Override
    public void onDisable() {
        savePlayerData();
        savePlacedBlocks();
    }

    // ---------- Global limit (admin-configurable, stored in config.yml) ----------

    public int getGlobalLimit() {
        return getConfig().getInt("global-limit", 3);
    }

    public void setGlobalLimit(int limit) {
        int clamped = Math.max(0, limit);
        getConfig().set("global-limit", clamped);
        saveConfig();
    }

    // ---------- Glow/show duration (admin-configurable, stored in config.yml) ----------

    public int getGlowDurationSeconds() {
        return getConfig().getInt("glow-duration-seconds", 5);
    }

    public void setGlowDurationSeconds(int seconds) {
        int clamped = Math.max(1, Math.min(seconds, 60));
        getConfig().set("glow-duration-seconds", clamped);
        saveConfig();
    }

    // ---------- Per-player counts ----------

    public int getCount(UUID uuid) {
        return playerCounts.getOrDefault(uuid, 0);
    }

    public void incrementCount(UUID uuid) {
        playerCounts.merge(uuid, 1, Integer::sum);
        savePlayerData();
    }

    public void decrementCount(UUID uuid) {
        if (uuid == null) return;
        int current = playerCounts.getOrDefault(uuid, 0);
        if (current <= 1) {
            playerCounts.remove(uuid);
        } else {
            playerCounts.put(uuid, current - 1);
        }
        savePlayerData();
    }

    // ---------- Placed-block ownership tracking ----------

    public void recordPlacedBlock(String locationKey, UUID owner) {
        placedBlocks.put(locationKey, owner);
        savePlacedBlocks();
    }

    public UUID removePlacedBlock(String locationKey) {
        UUID owner = placedBlocks.remove(locationKey);
        savePlacedBlocks();
        return owner;
    }

    /** All currently-placed light block locations belonging to the given player. */
    public List<Location> getPlacedLocationsForOwner(UUID owner) {
        List<Location> result = new ArrayList<>();
        for (Map.Entry<String, UUID> entry : placedBlocks.entrySet()) {
            if (!entry.getValue().equals(owner)) continue;
            Location loc = parseLocationKey(entry.getKey());
            if (loc != null) {
                result.add(loc);
            }
        }
        return result;
    }

    private Location parseLocationKey(String key) {
        String[] parts = key.split(":");
        if (parts.length != 4) return null;
        try {
            World world = Bukkit.getWorld(UUID.fromString(parts[0]));
            if (world == null) return null;
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            int z = Integer.parseInt(parts[3]);
            return new Location(world, x, y, z);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // ---------- Persistence ----------

    private void loadPlayerData() {
        if (!dataFile.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(dataFile);
        for (String key : yaml.getKeys(false)) {
            try {
                playerCounts.put(UUID.fromString(key), yaml.getInt(key));
            } catch (IllegalArgumentException ignored) {
                // skip malformed entries
            }
        }
    }

    private void savePlayerData() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, Integer> entry : playerCounts.entrySet()) {
            yaml.set(entry.getKey().toString(), entry.getValue());
        }
        try {
            yaml.save(dataFile);
        } catch (IOException e) {
            getLogger().warning("Could not save " + DATA_FILE_NAME + ": " + e.getMessage());
        }
    }

    private void loadPlacedBlocks() {
        if (!placedFile.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(placedFile);
        for (String key : yaml.getKeys(false)) {
            try {
                placedBlocks.put(key, UUID.fromString(yaml.getString(key)));
            } catch (IllegalArgumentException ignored) {
                // skip malformed entries
            }
        }
    }

    private void savePlacedBlocks() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<String, UUID> entry : placedBlocks.entrySet()) {
            yaml.set(entry.getKey(), entry.getValue().toString());
        }
        try {
            yaml.save(placedFile);
        } catch (IOException e) {
            getLogger().warning("Could not save " + PLACED_FILE_NAME + ": " + e.getMessage());
        }
    }
}
