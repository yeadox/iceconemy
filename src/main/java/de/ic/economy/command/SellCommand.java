package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.sell.SellGui;
import de.ic.economy.util.Texts;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SellCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public SellCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("iceconomy.sell")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("all")) {
            SellGui.sellAll(plugin, player);
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("hand")) {
            SellGui.sellHand(plugin, player);
            return true;
        }
        new SellGui(plugin, player).open(player);
        return true;
    }
}
