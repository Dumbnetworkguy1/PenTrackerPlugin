package com.yourname.pentracker.util;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class PdcUtil {

    private PdcUtil() {}

    public static boolean hasAnyKey(ItemStack stack, String... rawKeys) {
        if (stack == null) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return false;

        for (String raw : rawKeys) {
            NamespacedKey key = parse(raw);
            if (key != null) {
                if (meta.getPersistentDataContainer().has(key, PersistentDataType.STRING)
                        || meta.getPersistentDataContainer().has(key, PersistentDataType.INTEGER)
                        || meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static NamespacedKey parse(String raw) {
        String[] split = raw.split(":", 2);
        if (split.length != 2) return null;
        return new NamespacedKey(split[0], split[1]);
    }
}
