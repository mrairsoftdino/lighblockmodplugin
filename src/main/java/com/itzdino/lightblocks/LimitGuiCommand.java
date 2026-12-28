package com.itzdino.lightblocks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /lightblocklimit - opens the admin GUI for setting the global per-player limit. Requires lightblocks.admin. */
public final class LimitGuiCommand implements CommandExecutor {

    private final LightBlocksPlugin plugin;

    public LimitGuiCommand(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        // Admin-only: gated by the standard "lightblocks.admin" permission (default: op).
        if (!player.hasPermission("lightblocks.admin")) {
            player.sendMessage(Component.text("You don't have permission to use this.", NamedTextColor.RED));
            return true;
        }

        player.openInventory(LimitGuiListener.buildInventory(plugin));
        return true;
    }
}
