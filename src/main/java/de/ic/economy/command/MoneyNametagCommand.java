package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.Texts;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MoneyNametagCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public MoneyNametagCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("iceconomy.moneynametag")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        plugin.moneyNametagService().toggle(player);
        return true;
    }
}
