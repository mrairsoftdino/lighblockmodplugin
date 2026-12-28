package com.itzdino.lightblocks;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/** Handles clicks in the global-limit admin GUI (opened via /lightblocklimit). */
public final class LimitGuiListener implements Listener {

    private final LightBlocksPlugin plugin;

    public LimitGuiListener(LightBlocksPlugin plugin) {
        this.plugin = plugin;
    }

    static Inventory buildInventory(LightBlocksPlugin plugin) {
        LimitGuiHolder holder = new LimitGuiHolder();
        Inventory inv = Bukkit.createInventory(holder, 27, Component.text("Light Block Settings"));
        holder.setInventory(inv);

        // Row 1 (slots 10-16): global per-player limit
        inv.setItem(10, minusButton("-1"));
        inv.setItem(13, limitDisplay(plugin.getGlobalLimit()));
        inv.setItem(16, plusButton("+1"));

        // Row 2 (slots 19-25): /lightblockshow glow duration, in seconds
        inv.setItem(19, minusButton("-1s"));
        inv.setItem(22, glowDurationDisplay(plugin.getGlowDurationSeconds()));
        inv.setItem(25, plusButton("+1s"));

        return inv;
    }

    private static ItemStack minusButton(String label) {
        ItemStack item = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(label, NamedTextColor.RED).decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack plusButton(String label) {
        ItemStack item = new ItemStack(Material.GREEN_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(label, NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack limitDisplay(int limit) {
        ItemStack item = new ItemStack(Material.LIGHT, Math.max(1, Math.min(limit, 64)));
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Global Limit: " + limit, NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Max light blocks each player", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("can hold at once.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack glowDurationDisplay(int seconds) {
        ItemStack item = new ItemStack(Material.GLOWSTONE, Math.max(1, Math.min(seconds, 64)));
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Glow Duration: " + seconds + "s", NamedTextColor.YELLOW)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("How long /lightblock show", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("highlights a player's blocks.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof LimitGuiHolder)) return;

        event.setCancelled(true);

        if (event.getClickedInventory() == null || event.getClickedInventory().getHolder() == null) return;
        if (!(event.getClickedInventory().getHolder() instanceof LimitGuiHolder)) return;

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!player.hasPermission("lightblocks.admin")) return;

        int slot = event.getSlot();

        switch (slot) {
            case 10 -> {
                plugin.setGlobalLimit(plugin.getGlobalLimit() - 1);
                event.getInventory().setItem(13, limitDisplay(plugin.getGlobalLimit()));
            }
            case 16 -> {
                plugin.setGlobalLimit(plugin.getGlobalLimit() + 1);
                event.getInventory().setItem(13, limitDisplay(plugin.getGlobalLimit()));
            }
            case 19 -> {
                plugin.setGlowDurationSeconds(plugin.getGlowDurationSeconds() - 1);
                event.getInventory().setItem(22, glowDurationDisplay(plugin.getGlowDurationSeconds()));
            }
            case 25 -> {
                plugin.setGlowDurationSeconds(plugin.getGlowDurationSeconds() + 1);
                event.getInventory().setItem(22, glowDurationDisplay(plugin.getGlowDurationSeconds()));
            }
            default -> { /* clicked a filler/other slot, ignore */ }
        }
    }
}
