package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.bounty.BountyGui;
import de.ic.economy.util.Texts;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BountyCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public BountyCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("iceconomy.bounty")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length >= 3 && args[0].equalsIgnoreCase("add")) {
            add(player, args[1], args[2]);
            return true;
        }
        new BountyGui(plugin, 0).open(player);
        return true;
    }

    private void add(Player player, String targetName, String rawAmount) {
        Optional<UUID> targetUuid = plugin.balanceService().findPlayer(targetName);
        Player onlineTarget = Bukkit.getPlayerExact(targetName);
        if (onlineTarget != null) {
            plugin.balanceService().touch(onlineTarget);
            targetUuid = Optional.of(onlineTarget.getUniqueId());
        }
        if (targetUuid.isEmpty()) {
            player.sendMessage(Texts.color("&cPlayer not found. They must have joined once."));
            return;
        }
        Double amount = Texts.parseMoney(rawAmount);
        if (amount == null || amount <= 0) {
            player.sendMessage(Texts.color("&cUsage: /bounty add <player> <amount>"));
            return;
        }
        if (!plugin.balanceService().withdraw(player.getUniqueId(), amount)) {
            player.sendMessage(Texts.color("&cYou do not have enough money."));
            return;
        }
        String name = onlineTarget != null ? onlineTarget.getName() : plugin.balanceService().getName(targetUuid.get());
        plugin.bountyService().add(targetUuid.get(), name, amount);
        player.sendMessage(Texts.color("&aBounty increased: &f" + name + " &7+&c"
                + Texts.shortMoney(amount, plugin.currencySymbol())));
    }
}
