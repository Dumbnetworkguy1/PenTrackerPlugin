package com.yourname.pentracker.util;

import com.yourname.pentracker.PenTrackerPlugin;
import org.bukkit.ChatColor;

import java.text.DecimalFormat;

public final class MessageUtil {

    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.##");
    private static String prefix = "§8[§dPenTracker§8] §7";

    private MessageUtil() {}

    public static void init(PenTrackerPlugin plugin) {
        prefix = color(plugin.getConfig().getString("messages.prefix", "&8[&dPenTracker&8] &7"));
    }

    public static String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    public static String prefixed(String msg) {
        return prefix + color(msg);
    }

    public static String formatMoney(double value) {
        return MONEY.format(value);
    }

    public static double parseDouble(String input) {
        try {
            return Double.parseDouble(input.replace(",", ""));
        } catch (Exception e) {
            return 0;
        }
    }
}
