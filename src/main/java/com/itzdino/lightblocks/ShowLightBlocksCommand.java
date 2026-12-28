package com.itzdino.lightblocks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /lightblockshow - briefly outlines (glows) all of the player's own currently
 * placed light blocks, so they can find them again. The glow duration is
 * configured globally by admins via the /lightblocklimit GUI.
 */
public final class ShowLightBlocksCommand implements CommandExecutor {

    private final LightBlocksPlugin plugin;

    public ShowLightBlocksCommand(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (!player.hasPermission("lightblocks.use")) {
            player.sendMessage(Component.text("You don't have permission to use this.", NamedTextColor.RED));
            return true;
        }

        List<Location> locations = plugin.getPlacedLocationsForOwner(player.getUniqueId());
        if (locations.isEmpty()) {
            player.sendMessage(Component.text("You don't have any placed light blocks right now.", NamedTextColor.YELLOW));
            return true;
        }

        long durationTicks = plugin.getGlowDurationSeconds() * 20L;

        for (Location loc : locations) {
            if (loc.getWorld() == null) continue;

            BlockDisplay display = loc.getWorld().spawn(
                    loc.getBlock().getLocation(), BlockDisplay.class, entity -> {
                        entity.setBlock(Material.LIGHT.createBlockData());
                        entity.setGlowing(true);
                        entity.setGlowColorOverride(Color.YELLOW);
                        entity.setPersistent(false);
                    });

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!display.isDead()) {
                    display.remove();
                }
            }, durationTicks);
        }

        player.sendMessage(Component.text(
                "Highlighting " + locations.size() + " light block(s) for " + plugin.getGlowDurationSeconds() + "s.",
                NamedTextColor.AQUA));
        return true;
    }
}
