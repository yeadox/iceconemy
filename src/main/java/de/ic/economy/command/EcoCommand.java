package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.Texts;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class EcoCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public EcoCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("iceconomy.admin")) {
            sender.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadEconomyConfig();
            sender.sendMessage(Texts.color("&aICEconomy reloaded."));
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("scaleprices")) {
            Double multiplier = Texts.parseMoney(args[1]);
            if (multiplier == null || multiplier <= 0) {
                sender.sendMessage(Texts.color("&cUsage: /eco scaleprices <multiplier>"));
                return true;
            }
            int worths = plugin.priceService().scalePrices(multiplier);
            int shop = plugin.shopService().scalePrices(multiplier);
            plugin.priceService().ensureShopWorths(plugin.shopService().allItems());
            sender.sendMessage(Texts.color("&aScaled prices by &e" + Texts.shortNumber(multiplier)
                    + "&a. Worths: &f" + worths + " &7| &aShop items: &f" + shop));
            sender.sendMessage(Texts.color("&7Backups: worths.yml.backup-before-scale and shop.yml.backup-before-scale"));
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("scalebase")) {
            BaseSelection base = parseBase(args[1]);
            if (base == null) {
                sender.sendMessage(Texts.color("&cUsage: /eco scalebase <default|inflation|multiplier>"));
                return true;
            }
            plugin.getConfig().set("economy.base", base.name());
            plugin.getConfig().set("economy.custom-scale", base.multiplier());
            plugin.saveConfig();
            int shop = plugin.shopService().setBasePrices(base.multiplier());
            int worths = plugin.priceService().setBasePrices(base.multiplier(), plugin.shopService().allItems());
            sender.sendMessage(Texts.color("&aSet economy base to &e" + base.display()
                    + " &7(x" + Texts.shortNumber(base.multiplier()) + "&7)&a."));
            sender.sendMessage(Texts.color("&aWorths: &f" + worths + " &7| &aShop items: &f" + shop));
            sender.sendMessage(Texts.color("&7Backups: worths.yml.backup-before-scalebase and shop.yml.backup-before-scalebase"));
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("scalebalances")) {
            Double multiplier = Texts.parseMoney(args[1]);
            if (multiplier == null || multiplier <= 0) {
                sender.sendMessage(Texts.color("&cUsage: /eco scalebalances <multiplier>"));
                return true;
            }
            int accounts = plugin.balanceService().scaleBalances(multiplier);
            sender.sendMessage(Texts.color("&aScaled balances by &e" + Texts.shortNumber(multiplier)
                    + "&a. Accounts: &f" + accounts));
            sender.sendMessage(Texts.color("&7Backup: balances.yml.backup-before-scale"));
            return true;
        }
        if (args.length == 3) {
            Optional<UUID> uuid = plugin.balanceService().findPlayer(args[1]);
            if (uuid.isEmpty()) {
                Player player = Bukkit.getPlayerExact(args[1]);
                if (player != null) {
                    uuid = Optional.of(player.getUniqueId());
                }
            }
            Double amount = Texts.parseMoney(args[2]);
            if (uuid.isEmpty() || amount == null) {
                sender.sendMessage(Texts.color("&cUsage: /eco <give|take|set> <player> <amount>"));
                return true;
            }
            switch (args[0].toLowerCase(java.util.Locale.ROOT)) {
                case "give" -> plugin.balanceService().deposit(uuid.get(), amount);
                case "take" -> plugin.balanceService().withdraw(uuid.get(), amount);
                case "set" -> plugin.balanceService().set(uuid.get(), amount);
                default -> {
                    sender.sendMessage(Texts.color("&cUsage: /eco <give|take|set> <player> <amount>"));
                    return true;
                }
            }
            sender.sendMessage(Texts.color("&aBalance updated."));
            return true;
        }
        sender.sendMessage(Texts.color("&eEco Commands:"));
        sender.sendMessage(Texts.color("&7/eco give <player> <amount>"));
        sender.sendMessage(Texts.color("&7/eco take <player> <amount>"));
        sender.sendMessage(Texts.color("&7/eco set <player> <amount>"));
        sender.sendMessage(Texts.color("&7/eco scaleprices <multiplier>"));
        sender.sendMessage(Texts.color("&7/eco scalebase <default|inflation|multiplier>"));
        sender.sendMessage(Texts.color("&7/eco scalebalances <multiplier>"));
        sender.sendMessage(Texts.color("&7/eco reload"));
        return true;
    }

    private BaseSelection parseBase(String input) {
        String normalized = input.toLowerCase(java.util.Locale.ROOT);
        if (normalized.equals("default") || normalized.equals("normal")) {
            return new BaseSelection("default", "default", 1);
        }
        if (normalized.equals("inflation") || normalized.equals("100x")) {
            double multiplier = Math.max(1, plugin.getConfig().getDouble("economy.inflation-multiplier", 100));
            return new BaseSelection("inflation", "inflation", multiplier);
        }
        Double multiplier = Texts.parseMoney(input);
        if (multiplier == null || multiplier <= 0) {
            return null;
        }
        return new BaseSelection("custom", "custom", multiplier);
    }

    private record BaseSelection(String name, String display, double multiplier) {
    }
}
