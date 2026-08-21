package de.ic.economy.placeholder;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.Texts;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class EconomyPlaceholderExpansion extends PlaceholderExpansion {
    private final ICEconomyPlugin plugin;

    public EconomyPlaceholderExpansion(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "iceconomy";
    }

    @Override
    public @NotNull String getAuthor() {
        return "IC";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null || player.getUniqueId() == null) {
            return "";
        }
        double balance = plugin.balanceService().get(player.getUniqueId());
        return switch (params.toLowerCase(java.util.Locale.ROOT)) {
            case "balance" -> String.valueOf(Math.round(balance));
            case "balance_short" -> Texts.shortNumber(balance);
            case "balance_formatted" -> Texts.money(balance, plugin.currencySymbol());
            case "balance_short_money" -> Texts.shortMoney(balance, plugin.currencySymbol());
            default -> null;
        };
    }
}
