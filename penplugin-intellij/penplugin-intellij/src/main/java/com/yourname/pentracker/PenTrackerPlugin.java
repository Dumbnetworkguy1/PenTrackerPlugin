package com.yourname.pentracker;

import com.yourname.pentracker.command.PenTrackerCommand;
import com.yourname.pentracker.command.VaultPassthroughCommand;
import com.yourname.pentracker.gui.TrackerMenu;
import com.yourname.pentracker.listener.MenuListener;
import com.yourname.pentracker.listener.PlayerActivityListener;
import com.yourname.pentracker.service.CookieTrackerService;
import com.yourname.pentracker.service.FishingTrackerService;
import com.yourname.pentracker.service.MoneyTrackerService;
import com.yourname.pentracker.service.PlayerStateService;
import com.yourname.pentracker.service.ShardTrackerService;
import com.yourname.pentracker.service.VaultCacheService;
import com.yourname.pentracker.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class PenTrackerPlugin extends JavaPlugin {

    private MoneyTrackerService moneyTrackerService;
    private ShardTrackerService shardTrackerService;
    private CookieTrackerService cookieTrackerService;
    private FishingTrackerService fishingTrackerService;
    private PlayerStateService playerStateService;
    private VaultCacheService vaultCacheService;
    private TrackerMenu trackerMenu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        MessageUtil.init(this);

        this.moneyTrackerService = new MoneyTrackerService();
        this.shardTrackerService = new ShardTrackerService();
        this.cookieTrackerService = new CookieTrackerService();
        this.fishingTrackerService = new FishingTrackerService();
        this.playerStateService = new PlayerStateService(this);
        this.vaultCacheService = new VaultCacheService();
        this.trackerMenu = new TrackerMenu(this, moneyTrackerService, shardTrackerService,
                cookieTrackerService, fishingTrackerService, playerStateService, vaultCacheService);

        Bukkit.getPluginManager().registerEvents(new PlayerActivityListener(this, playerStateService), this);
        Bukkit.getPluginManager().registerEvents(new MenuListener(trackerMenu), this);

        PenTrackerCommand penTrackerCommand = new PenTrackerCommand(
                this,
                moneyTrackerService,
                shardTrackerService,
                cookieTrackerService,
                fishingTrackerService,
                playerStateService,
                vaultCacheService,
                trackerMenu
        );
        registerCommand("pentracker", penTrackerCommand);
        registerCommand("v", new VaultPassthroughCommand(this, vaultCacheService));

        getLogger().info("PenTrackerPlugin enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("PenTrackerPlugin disabled.");
    }

    private void registerCommand(String name, Object executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            throw new IllegalStateException("Command '" + name + "' is missing from plugin.yml");
        }
        if (executor instanceof org.bukkit.command.CommandExecutor ce) {
            command.setExecutor(ce);
        }
        if (executor instanceof org.bukkit.command.TabCompleter tc) {
            command.setTabCompleter(tc);
        }
    }
}
