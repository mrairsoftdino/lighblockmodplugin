package com.itzdino.lightblocks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/** /lightblock - gives the player a light block item, up to the global limit. */
public final class GiveLightBlockCommand implements CommandExecutor {

    private final LightBlocksPlugin plugin;

    public GiveLightBlockCommand(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (!player.hasPermission("lightblocks.use")) {
            player.sendMessage(Component.text("You don't have permission to get a light block.", NamedTextColor.RED));
            return true;
        }

        int limit = plugin.getGlobalLimit();
        int current = plugin.getCount(player.getUniqueId());

        if (current >= limit) {
            player.sendMessage(Component.text(
                    "You already have " + current + "/" + limit + " light blocks out. Place or have an admin recover one first.",
                    NamedTextColor.RED));
            return true;
        }

        ItemStack item = new ItemStack(Material.LIGHT, 1);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Light Block", NamedTextColor.YELLOW));
        meta.getPersistentDataContainer().set(
                LightBlockKeys.lightBlockMarker(plugin), PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(
                LightBlockKeys.ownerUuid(plugin), PersistentDataType.STRING, player.getUniqueId().toString());
        item.setItemMeta(meta);

        player.getInventory().addItem(item);
        plugin.incrementCount(player.getUniqueId());

        player.sendMessage(Component.text(
                "You received a light block. (" + (current + 1) + "/" + limit + ")",
                NamedTextColor.GREEN));
        return true;
    }
}
