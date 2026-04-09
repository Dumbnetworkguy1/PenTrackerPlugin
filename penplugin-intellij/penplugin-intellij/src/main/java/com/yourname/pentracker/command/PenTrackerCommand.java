package com.yourname.pentracker.command;

import com.yourname.pentracker.PenTrackerPlugin;
import com.yourname.pentracker.gui.TrackerMenu;
import com.yourname.pentracker.service.CookieTrackerService;
import com.yourname.pentracker.service.FishingTrackerService;
import com.yourname.pentracker.service.MoneyTrackerService;
import com.yourname.pentracker.service.PlayerStateService;
import com.yourname.pentracker.service.ShardTrackerService;
import com.yourname.pentracker.service.VaultCacheService;
import com.yourname.pentracker.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class PenTrackerCommand implements CommandExecutor, TabCompleter {

    private final PenTrackerPlugin plugin;
    private final MoneyTrackerService moneyTrackerService;
    private final ShardTrackerService shardTrackerService;
    private final CookieTrackerService cookieTrackerService;
    private final FishingTrackerService fishingTrackerService;
    private final PlayerStateService playerStateService;
    private final VaultCacheService vaultCacheService;
    private final TrackerMenu trackerMenu;

    public PenTrackerCommand(
            PenTrackerPlugin plugin,
            MoneyTrackerService moneyTrackerService,
            ShardTrackerService shardTrackerService,
            CookieTrackerService cookieTrackerService,
            FishingTrackerService fishingTrackerService,
            PlayerStateService playerStateService,
            VaultCacheService vaultCacheService,
            TrackerMenu trackerMenu
    ) {
        this.plugin = plugin;
        this.moneyTrackerService = moneyTrackerService;
        this.shardTrackerService = shardTrackerService;
        this.cookieTrackerService = cookieTrackerService;
        this.fishingTrackerService = fishingTrackerService;
        this.playerStateService = playerStateService;
        this.vaultCacheService = vaultCacheService;
        this.trackerMenu = trackerMenu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "money" -> handleMoney(player);
            case "shards" -> handleShards(player);
            case "prestige" -> handlePrestige(player);
            case "fishing" -> handleFishing(player);
            case "cookies" -> handleCookies(player);
            case "vaults" -> handleVaults(player);
            case "menu" -> trackerMenu.open(player);
            case "clear" -> {
                moneyTrackerService.clear(player.getUniqueId());
                shardTrackerService.clear(player.getUniqueId());
                player.sendMessage(MessageUtil.color("&aPenTracker money and shard tracking cleared."));
            }
            case "simulate" -> handleSimulate(player, args);
            default -> sendHelp(player);
        }
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(MessageUtil.prefixed("&dCommands: &f/pt money&7, &f/pt shards&7, &f/pt prestige&7, &f/pt fishing&7, &f/pt cookies&7, &f/pt vaults&7, &f/pt menu&7, &f/pt clear"));
        player.sendMessage(MessageUtil.prefixed("&7Vault access uses &f/v <number>&7."));
    }

    private void handleMoney(Player player) {
        double total = moneyTrackerService.getHourlyTotal(player.getUniqueId());
        int count = moneyTrackerService.getSellCount(player.getUniqueId());
        player.sendMessage(MessageUtil.prefixed("&aMoney/hour: &e$" + MessageUtil.formatMoney(total)));
        player.sendMessage(MessageUtil.prefixed("&aSell count: &e" + count));
    }

    private void handleShards(Player player) {
        double total = shardTrackerService.getHourlyTotal(player.getUniqueId());
        double balance = shardTrackerService.getBalance(player.getUniqueId());
        player.sendMessage(MessageUtil.prefixed("&bShards/hour: &f" + MessageUtil.formatMoney(total)));
        player.sendMessage(MessageUtil.prefixed("&bShard balance: &f" + MessageUtil.formatMoney(balance)));
    }

    private void handlePrestige(Player player) {
        int prestige = playerStateService.getPrestige(player.getUniqueId());
        long idleSeconds = playerStateService.getIdleMillis(player.getUniqueId()) / 1000L;
        player.sendMessage(MessageUtil.prefixed("&dPrestige: &f" + prestige));
        player.sendMessage(MessageUtil.prefixed("&7Idle: &f" + idleSeconds + "s"));
    }

    private void handleFishing(Player player) {
        FishingTrackerService.FishingSummary summary = fishingTrackerService.scanPlayer(player);
        player.sendMessage(MessageUtil.prefixed("&3Fish items: &f" + summary.totalFish()));
        player.sendMessage(MessageUtil.prefixed("&3Estimated fish value: &f$" + MessageUtil.formatMoney(summary.totalValue())));
    }

    private void handleCookies(Player player) {
        CookieTrackerService.CookieSummary summary = cookieTrackerService.scanPlayer(player);
        player.sendMessage(MessageUtil.prefixed("&6Cookies found: &f" + summary.cookieCount()));
        player.sendMessage(MessageUtil.prefixed("&6Estimated cookie value: &f$" + MessageUtil.formatMoney(summary.totalValue())));
    }

    private void handleVaults(Player player) {
        player.sendMessage(MessageUtil.prefixed("&5Use &f/v <number> &5to open a vault."));
        player.sendMessage(MessageUtil.prefixed("&5Cached vaults tracked this session: &f" + vaultCacheService.getKnownVaultCount(player.getUniqueId())));
    }

    private void handleSimulate(Player player, String[] args) {
        if (!player.isOp()) {
            player.sendMessage(MessageUtil.prefixed("&cThis subcommand is OP-only."));
            return;
        }
        if (args.length < 3) {
            player.sendMessage(MessageUtil.prefixed("&cUsage: /pt simulate <money|shards|prestige> <amount>"));
            return;
        }
        switch (args[1].toLowerCase()) {
            case "money" -> moneyTrackerService.recordSell(player.getUniqueId(), MessageUtil.parseDouble(args[2]));
            case "shards" -> shardTrackerService.recordShardGain(player.getUniqueId(), MessageUtil.parseDouble(args[2]));
            case "prestige" -> playerStateService.setPrestige(player.getUniqueId(), (int) MessageUtil.parseDouble(args[2]));
            default -> {
                player.sendMessage(MessageUtil.prefixed("&cUnknown simulate target."));
                return;
            }
        }
        player.sendMessage(MessageUtil.prefixed("&aSimulated " + args[1] + " update."));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> values = new ArrayList<>();
        if (args.length == 1) {
            values.add("money");
            values.add("shards");
            values.add("prestige");
            values.add("fishing");
            values.add("cookies");
            values.add("vaults");
            values.add("menu");
            values.add("clear");
            values.add("simulate");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("simulate")) {
            values.add("money");
            values.add("shards");
            values.add("prestige");
        }
        return values;
    }
}
