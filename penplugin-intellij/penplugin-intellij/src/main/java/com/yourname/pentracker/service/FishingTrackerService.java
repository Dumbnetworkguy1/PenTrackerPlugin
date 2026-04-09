package com.yourname.pentracker.service;

import com.yourname.pentracker.util.PdcUtil;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FishingTrackerService {

    public FishingSummary scanPlayer(Player player) {
        int totalFish = 0;
        double totalValue = 0;
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack == null || stack.getType().isAir()) continue;
            if (looksLikeFish(stack)) {
                totalFish += stack.getAmount();
                totalValue += stack.getAmount() * estimateValue(stack);
            }
        }
        return new FishingSummary(totalFish, totalValue);
    }

    private boolean looksLikeFish(ItemStack stack) {
        String material = stack.getType().name();
        if (material.contains("FISH") || material.contains("COD") || material.contains("SALMON") || material.contains("PUFFERFISH") || material.contains("TROPICAL_FISH")) {
            return true;
        }
        return PdcUtil.hasAnyKey(stack,
                "fishsellplugin:fish_catch_source",
                "fishsellplugin:fish_owner_uuid"
        );
    }

    private double estimateValue(ItemStack stack) {
        if (PdcUtil.hasAnyKey(stack, "fishsellplugin:fish_catch_source")) {
            return 45.0;
        }
        return 15.0;
    }

    public record FishingSummary(int totalFish, double totalValue) {}
}
