package com.yourname.pentracker.service;

import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VaultCacheService {

    private final Map<UUID, Map<Integer, ItemStack[]>> cache = new HashMap<>();

    public void cacheVault(UUID uuid, int vault, ItemStack[] snapshot) {
        cache.computeIfAbsent(uuid, k -> new HashMap<>()).put(vault, cloneItems(snapshot));
    }

    public ItemStack[] getVault(UUID uuid, int vault) {
        Map<Integer, ItemStack[]> playerCache = cache.get(uuid);
        if (playerCache == null) return null;
        ItemStack[] items = playerCache.get(vault);
        return items == null ? null : cloneItems(items);
    }

    public int getKnownVaultCount(UUID uuid) {
        return cache.getOrDefault(uuid, Map.of()).size();
    }

    private ItemStack[] cloneItems(ItemStack[] items) {
        return Arrays.stream(items)
                .map(item -> item == null ? null : item.clone())
                .toArray(ItemStack[]::new);
    }
}
