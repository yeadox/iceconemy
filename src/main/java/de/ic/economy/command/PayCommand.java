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

public class PayCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public PayCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("iceconomy.pay")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length != 2) {
            player.sendMessage(Texts.color("&cUsage: /pay <player> <amount>"));
            return true;
        }

        Optional<UUID> targetUuid = plugin.balanceService().findPlayer(args[0]);
        Player onlineTarget = Bukkit.getPlayerExact(args[0]);
        if (onlineTarget != null) {
            plugin.balanceService().touch(onlineTarget);
            targetUuid = Optional.of(onlineTarget.getUniqueId());
        }
        if (targetUuid.isEmpty()) {
            player.sendMessage(Texts.color("&cPlayer not found."));
            return true;
        }
        if (targetUuid.get().equals(player.getUniqueId())) {
            player.sendMessage(Texts.color("&cYou cannot pay yourself."));
            return true;
        }

        Double amount = Texts.parseMoney(args[1]);
        if (amount == null || amount <= 0) {
            player.sendMessage(Texts.color("&cUsage: /pay <player> <amount>"));
            return true;
        }
        if (!plugin.balanceService().withdraw(player.getUniqueId(), amount)) {
            player.sendMessage(Texts.color("&cYou do not have enough money."));
            return true;
        }

        plugin.balanceService().deposit(targetUuid.get(), amount);
        String targetName = plugin.balanceService().getName(targetUuid.get());
        player.sendMessage(Texts.color("&aPaid &e" + Texts.shortMoney(amount, plugin.currencySymbol())
                + " &7to &f" + targetName));
        if (onlineTarget != null) {
            onlineTarget.sendMessage(Texts.color("&aYou received &e" + Texts.shortMoney(amount, plugin.currencySymbol())
                    + " &7from &f" + player.getName() + "&a."));
        }
        return true;
    }
}
