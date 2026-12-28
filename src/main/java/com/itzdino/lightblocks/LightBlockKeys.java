package com.itzdino.lightblocks;

import org.bukkit.NamespacedKey;

/** Shared PersistentDataContainer keys, so the marker logic lives in one place. */
public final class LightBlockKeys {

    private LightBlockKeys() {}

    public static NamespacedKey lightBlockMarker(LightBlocksPlugin plugin) {
        return new NamespacedKey(plugin, "lightblocks_item");
    }

    public static NamespacedKey ownerUuid(LightBlocksPlugin plugin) {
        return new NamespacedKey(plugin, "lightblocks_owner");
    }

    public static NamespacedKey toolMarker(LightBlocksPlugin plugin) {
        return new NamespacedKey(plugin, "lightblocks_tool");
    }
}
