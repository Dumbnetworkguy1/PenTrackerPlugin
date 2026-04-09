package com.yourname.pentracker.listener;

import com.yourname.pentracker.gui.TrackerMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MenuListener implements Listener {

    private final TrackerMenu trackerMenu;

    public MenuListener(TrackerMenu trackerMenu) {
        this.trackerMenu = trackerMenu;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!TrackerMenu.TITLE.equals(event.getView().getTitle())) return;

        event.setCancelled(true);
        if (event.getCurrentItem() == null) return;

        Material type = event.getCurrentItem().getType();
        switch (type) {
            case GOLD_INGOT -> player.performCommand("pt money");
            case DIAMOND -> player.performCommand("pt shards");
            case FISHING_ROD -> player.performCommand("pt fishing");
            case COOKIE -> player.performCommand("pt cookies");
            case ENDER_CHEST -> player.performCommand("pt vaults");
            case NETHER_STAR -> player.performCommand("pt prestige");
            case BARRIER -> player.performCommand("pt clear");
            default -> { }
        }
    }
}
