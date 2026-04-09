package com.yourname.pentracker.service;

import com.yourname.pentracker.PenTrackerPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerStateService {

    private final PenTrackerPlugin plugin;
    private final Map<UUID, Integer> prestigeByPlayer = new HashMap<>();
    private final Map<UUID, Long> lastActivity = new HashMap<>();
    private final Map<UUID, Boolean> afkMap = new HashMap<>();

    public PlayerStateService(PenTrackerPlugin plugin) {
        this.plugin = plugin;
    }

    public void setPrestige(UUID uuid, int prestige) {
        prestigeByPlayer.put(uuid, Math.max(0, prestige));
    }

    public int getPrestige(UUID uuid) {
        return prestigeByPlayer.getOrDefault(uuid, 0);
    }

    public void markActivity(UUID uuid) {
        lastActivity.put(uuid, System.currentTimeMillis());
        afkMap.put(uuid, false);
    }

    public long getIdleMillis(UUID uuid) {
        return System.currentTimeMillis() - lastActivity.getOrDefault(uuid, System.currentTimeMillis());
    }

    public boolean isAfk(UUID uuid) {
        return afkMap.getOrDefault(uuid, false);
    }

    public void setAfk(UUID uuid, boolean afk) {
        afkMap.put(uuid, afk);
    }
}
