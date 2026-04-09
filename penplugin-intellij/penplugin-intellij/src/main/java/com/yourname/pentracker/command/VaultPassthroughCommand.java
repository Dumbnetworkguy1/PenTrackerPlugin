package com.yourname.pentracker.command;

import com.yourname.pentracker.PenTrackerPlugin;
import com.yourname.pentracker.service.VaultCacheService;
import com.yourname.pentracker.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class VaultPassthroughCommand implements CommandExecutor {

    private final PenTrackerPlugin plugin;
    private final VaultCacheService vaultCacheService;

    public VaultPassthroughCommand(PenTrackerPlugin plugin, VaultCacheService vaultCacheService) {
        this.plugin = plugin;
        this.vaultCacheService = vaultCacheService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(MessageUtil.prefixed("&cUsage: /v <number>"));
            return true;
        }

        int vaultNumber;
        try {
            vaultNumber = Integer.parseInt(args[0]);
        } catch (NumberFormatException ex) {
            player.sendMessage(MessageUtil.prefixed("&cVault must be a number."));
            return true;
        }

        // Simple snapshot before forwarding. This is not a true ender chest vault cache,
        // but it keeps the project buildable without depending on a specific vault plugin API.
        ItemStack[] snapshot = player.getInventory().getContents();
        vaultCacheService.cacheVault(player.getUniqueId(), vaultNumber, snapshot);

        boolean ok = Bukkit.dispatchCommand(player, "v " + vaultNumber);
        if (!ok) {
            player.sendMessage(MessageUtil.prefixed("&cThe server did not handle /v " + vaultNumber + ". Make sure your vault plugin owns that command or rename this wrapper."));
            plugin.getLogger().warning("/v passthrough failed for " + player.getName() + " vault " + vaultNumber);
        }
        return true;
    }
}
