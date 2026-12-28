package com.itzdino.lightblocks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

/** /lighttool - gives an admin the special pickaxe used to recover placed light blocks. Requires lightblocks.admin. */
public final class LightToolCommand implements CommandExecutor {

    private final LightBlocksPlugin plugin;

    public LightToolCommand(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        // Admin-only: gated by the standard "lightblocks.admin" permission (default: op),
        // declared in plugin.yml. No hardcoded player names.
        if (!player.hasPermission("lightblocks.admin")) {
            player.sendMessage(Component.text("You don't have permission to use this.", NamedTextColor.RED));
            return true;
        }

        ItemStack tool = new ItemStack(Material.DIAMOND_PICKAXE, 1);
        ItemMeta meta = tool.getItemMeta();
        meta.displayName(Component.text("Light Block Recovery Tool", NamedTextColor.AQUA)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Breaks light blocks and returns", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("them as items instead of destroying them.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(
                LightBlockKeys.toolMarker(plugin), PersistentDataType.BYTE, (byte) 1);
        tool.setItemMeta(meta);

        player.getInventory().addItem(tool);
        player.sendMessage(Component.text("You received the Light Block Recovery Tool.", NamedTextColor.GREEN));
        return true;
    }
}
