package de.ic.economy.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import org.bukkit.ChatColor;

public final class Texts {
    private static final DecimalFormat SHORT = new DecimalFormat("#.#", DecimalFormatSymbols.getInstance(Locale.US));
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));

    private Texts() {
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    public static String stripColor(String text) {
        return ChatColor.stripColor(color(text));
    }

    public static String money(double amount, String symbol) {
        return symbol + MONEY.format(amount);
    }

    public static String shortMoney(double amount, String symbol) {
        return symbol + shortNumber(amount);
    }

    public static String shortNumber(double amount) {
        double abs = Math.abs(amount);
        if (abs >= 1_000_000_000_000.0) {
            return SHORT.format(amount / 1_000_000_000_000.0) + "T";
        }
        if (abs >= 1_000_000_000.0) {
            return SHORT.format(amount / 1_000_000_000.0) + "B";
        }
        if (abs >= 1_000_000.0) {
            return SHORT.format(amount / 1_000_000.0) + "M";
        }
        if (abs >= 1_000.0) {
            return SHORT.format(amount / 1_000.0) + "K";
        }
        return MONEY.format(amount);
    }

    public static Double parseMoney(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String input = raw.trim().replace(",", "").replace("$", "").toLowerCase(Locale.ROOT);
        double multiplier = 1.0;
        if (input.endsWith("k")) {
            multiplier = 1_000.0;
            input = input.substring(0, input.length() - 1);
        } else if (input.endsWith("m")) {
            multiplier = 1_000_000.0;
            input = input.substring(0, input.length() - 1);
        } else if (input.endsWith("b")) {
            multiplier = 1_000_000_000.0;
            input = input.substring(0, input.length() - 1);
        } else if (input.endsWith("t")) {
            multiplier = 1_000_000_000_000.0;
            input = input.substring(0, input.length() - 1);
        }

        try {
            double parsed = Double.parseDouble(input);
            if (!Double.isFinite(parsed) || parsed < 0) {
                return null;
            }
            return parsed * multiplier;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public static String humanMaterial(String materialName) {
        String[] pieces = materialName.toLowerCase(Locale.ROOT).split("_");
        StringBuilder builder = new StringBuilder();
        for (String piece : pieces) {
            if (piece.isBlank()) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(piece.charAt(0))).append(piece.substring(1));
        }
        return builder.toString();
    }
}
