package com.yourname.pentracker.listener;

import com.yourname.pentracker.PenTrackerPlugin;
import com.yourname.pentracker.service.PlayerStateService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitTask;

public class PlayerActivityListener implements Listener {

    private final PenTrackerPlugin plugin;
    private final PlayerStateService playerStateService;
    private final BukkitTask afkTask;

    public PlayerActivityListener(PenTrackerPlugin plugin, PlayerStateService playerStateService) {
        this.plugin = plugin;
        this.playerStateService = playerStateService;
        this.afkTask = startAfkTask();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        playerStateService.markActivity(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null) return;
        if (event.getFrom().distanceSquared(event.getTo()) > 0.0001) {
            playerStateService.markActivity(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        playerStateService.markActivity(event.getPlayer().getUniqueId());
    }

    private BukkitTask startAfkTask() {
        boolean enabled = plugin.getConfig().getBoolean("afk.enabled", true);
        if (!enabled) return null;
        long thresholdMs = plugin.getConfig().getLong("afk.threshold-seconds", 600L) * 1000L;
        String dispatch = plugin.getConfig().getString("afk.dispatch-command", "afk");

        return Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (playerStateService.getIdleMillis(player.getUniqueId()) >= thresholdMs) {
                    if (!playerStateService.isAfk(player.getUniqueId())) {
                        playerStateService.setAfk(player.getUniqueId(), true);
                        Bukkit.dispatchCommand(player, dispatch);
                    }
                } else if (playerStateService.isAfk(player.getUniqueId())) {
                    playerStateService.setAfk(player.getUniqueId(), false);
                }
            }
        }, 20L, 20L);
    }
}
