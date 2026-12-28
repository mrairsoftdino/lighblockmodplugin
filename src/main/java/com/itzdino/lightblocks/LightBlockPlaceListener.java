package com.itzdino.lightblocks;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

/** Records which player a placed light block belongs to, so it can be recovered and credited back later. */
public final class LightBlockPlaceListener implements Listener {

    private final LightBlocksPlugin plugin;

    public LightBlockPlaceListener(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item == null || !item.hasItemMeta()) return;

        var pdc = item.getItemMeta().getPersistentDataContainer();
        if (!pdc.has(LightBlockKeys.lightBlockMarker(plugin), PersistentDataType.BYTE)) return;

        String ownerString = pdc.get(LightBlockKeys.ownerUuid(plugin), PersistentDataType.STRING);
        if (ownerString == null) return;

        UUID owner;
        try {
            owner = UUID.fromString(ownerString);
        } catch (IllegalArgumentException e) {
            return;
        }

        Location loc = event.getBlockPlaced().getLocation();
        plugin.recordPlacedBlock(locationKey(loc), owner);
    }

    static String locationKey(Location loc) {
        return loc.getWorld().getUID() + ":" + loc.getBlockX() + ":" + loc.getBlockY() + ":" + loc.getBlockZ();
    }
}
