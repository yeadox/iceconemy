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
        sender.sendMessage(Texts.color("&7/eco reload"));
        return true;
    }
}
