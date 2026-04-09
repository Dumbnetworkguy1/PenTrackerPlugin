package com.yourname.pentracker.gui;

import com.yourname.pentracker.PenTrackerPlugin;
import com.yourname.pentracker.service.CookieTrackerService;
import com.yourname.pentracker.service.FishingTrackerService;
import com.yourname.pentracker.service.MoneyTrackerService;
import com.yourname.pentracker.service.PlayerStateService;
import com.yourname.pentracker.service.ShardTrackerService;
import com.yourname.pentracker.service.VaultCacheService;
import com.yourname.pentracker.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class TrackerMenu {

    public static final String TITLE = MessageUtil.color("&8PenTracker");

    private final PenTrackerPlugin plugin;
    private final MoneyTrackerService moneyTrackerService;
    private final ShardTrackerService shardTrackerService;
    private final CookieTrackerService cookieTrackerService;
    private final FishingTrackerService fishingTrackerService;
    private final PlayerStateService playerStateService;
    private final VaultCacheService vaultCacheService;

    public TrackerMenu(PenTrackerPlugin plugin,
                       MoneyTrackerService moneyTrackerService,
                       ShardTrackerService shardTrackerService,
                       CookieTrackerService cookieTrackerService,
                       FishingTrackerService fishingTrackerService,
                       PlayerStateService playerStateService,
                       VaultCacheService vaultCacheService) {
        this.plugin = plugin;
        this.moneyTrackerService = moneyTrackerService;
        this.shardTrackerService = shardTrackerService;
        this.cookieTrackerService = cookieTrackerService;
        this.fishingTrackerService = fishingTrackerService;
        this.playerStateService = playerStateService;
        this.vaultCacheService = vaultCacheService;
    }

    public void open(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, TITLE);
        fillBorders(gui);

        gui.setItem(10, build(Material.GOLD_INGOT, "&aMoney Stats",
                "&7Last hour: &e$" + MessageUtil.formatMoney(moneyTrackerService.getHourlyTotal(player.getUniqueId())),
                "&7Sell count: &e" + moneyTrackerService.getSellCount(player.getUniqueId()),
                "&8Click runs &f/pt money"
        ));
        gui.setItem(11, build(Material.DIAMOND, "&bShard Stats",
                "&7Last hour: &f" + MessageUtil.formatMoney(shardTrackerService.getHourlyTotal(player.getUniqueId())),
                "&7Balance: &f" + MessageUtil.formatMoney(shardTrackerService.getBalance(player.getUniqueId())),
                "&8Click runs &f/pt shards"
        ));
        gui.setItem(12, build(Material.FISHING_ROD, "&3Fishing Stats",
                "&7Fish count: &f" + fishingTrackerService.scanPlayer(player).totalFish(),
                "&7Value: &f$" + MessageUtil.formatMoney(fishingTrackerService.scanPlayer(player).totalValue()),
                "&8Click runs &f/pt fishing"
        ));
        gui.setItem(13, build(Material.COOKIE, "&6Cookie Stats",
                "&7Cookie count: &f" + cookieTrackerService.scanPlayer(player).cookieCount(),
                "&7Value: &f$" + MessageUtil.formatMoney(cookieTrackerService.scanPlayer(player).totalValue()),
                "&8Click runs &f/pt cookies"
        ));
        gui.setItem(14, build(Material.ENDER_CHEST, "&5Vaults",
                "&7Known cached entries: &f" + vaultCacheService.getKnownVaultCount(player.getUniqueId()),
                "&7Vault command: &f/v <number>",
                "&8Click shows help"
        ));
        gui.setItem(15, build(Material.NETHER_STAR, "&dPrestige",
                "&7Current prestige: &f" + playerStateService.getPrestige(player.getUniqueId()),
                "&7Idle: &f" + (playerStateService.getIdleMillis(player.getUniqueId()) / 1000L) + "s",
                "&8Click runs &f/pt prestige"
        ));
        gui.setItem(22, build(Material.BARRIER, "&cClear Tracking",
                "&7Clears money and shard tracking",
                "&8Click runs &f/pt clear"
        ));

        player.openInventory(gui);
    }

    private void fillBorders(Inventory gui) {
        ItemStack glass = build(Material.GRAY_STAINED_GLASS_PANE, " ");
        int[] borderSlots = {0,1,2,3,4,5,6,7,8,9,17,18,19,20,21,23,24,25,26};
        for (int slot : borderSlots) {
            gui.setItem(slot, glass);
        }
    }

    private ItemStack build(Material material, String name, String... loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        meta.setDisplayName(MessageUtil.color(name));
        List<String> lore = new ArrayList<>();
        for (String line : loreLines) lore.add(MessageUtil.color(line));
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        return item;
    }
}
