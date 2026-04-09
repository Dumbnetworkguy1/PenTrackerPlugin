package com.yourname.pentracker.service;

import com.yourname.pentracker.util.PdcUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CookieTrackerService {

    private static final double COOKIE_VALUE = 2000.0;

    public CookieSummary scanPlayer(Player player) {
        int count = 0;
        double total = 0;
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack == null || stack.getType().isAir()) continue;
            if (looksLikeCookie(stack)) {
                count += stack.getAmount();
                total += stack.getAmount() * COOKIE_VALUE;
            }
        }
        return new CookieSummary(count, total);
    }

    private boolean looksLikeCookie(ItemStack stack) {
        if (stack.getType().name().contains("COOKIE")) return true;
        return PdcUtil.hasAnyKey(stack,
                "penbakery:bakery_cookie",
                "penbakery:cookie_prestige",
                "penbakery:super_cookie"
        );
    }

    public record CookieSummary(int cookieCount, double totalValue) {}
}
