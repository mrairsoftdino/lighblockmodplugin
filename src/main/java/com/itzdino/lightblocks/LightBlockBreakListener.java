package com.itzdino.lightblocks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

/**
 * When a light block is broken:
 *  - with the admin recovery tool, or by the player who placed it: cancels the normal
 *    (silk-touch-only) drop rule and gives the breaker a fresh light block item instead,
 *    crediting the slot back to whoever placed it.
 *  - broken by someone else without the tool: left to vanilla rules (light blocks only
 *    drop with Silk Touch), but we still free up the original placer's slot since the
 *    block is gone either way.
 */
public final class LightBlockBreakListener implements Listener {

    private final LightBlocksPlugin plugin;

    public LightBlockBreakListener(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.LIGHT) return;

        Location loc = event.getBlock().getLocation();
        String key = LightBlockPlaceListener.locationKey(loc);
        UUID owner = plugin.removePlacedBlock(key);

        Player player = event.getPlayer();
        boolean usingTool = isRecoveryTool(player.getInventory().getItemInMainHand());
        boolean isOwnerBreakingItThemselves = owner != null && owner.equals(player.getUniqueId());

        if (usingTool || isOwnerBreakingItThemselves) {
            // Recovery tool, or the player breaking their own placed light block:
            // always drop a usable light block item ourselves, skip vanilla drop rules
            // (vanilla would otherwise require Silk Touch to get the block back).
            event.setDropItems(false);

            ItemStack recovered = new ItemStack(Material.LIGHT, 1);
            ItemMeta meta = recovered.getItemMeta();
            meta.displayName(Component.text("Light Block", NamedTextColor.YELLOW));
            meta.getPersistentDataContainer().set(
                    LightBlockKeys.lightBlockMarker(plugin), PersistentDataType.BYTE, (byte) 1);
            if (owner != null) {
                meta.getPersistentDataContainer().set(
                        LightBlockKeys.ownerUuid(plugin), PersistentDataType.STRING, owner.toString());
            }
            recovered.setItemMeta(meta);

            loc.getWorld().dropItemNaturally(loc, recovered);

            if (usingTool) {
                player.sendMessage(Component.text("Light block recovered.", NamedTextColor.AQUA));
            } else {
                player.sendMessage(Component.text("You picked your light block back up.", NamedTextColor.AQUA));
            }
        }

        if (owner != null) {
            plugin.decrementCount(owner);
        }
    }

    private boolean isRecoveryTool(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer()
                .has(LightBlockKeys.toolMarker(plugin), PersistentDataType.BYTE);
    }
}
