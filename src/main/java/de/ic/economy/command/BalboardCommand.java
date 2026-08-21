package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.Texts;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BalboardCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public BalboardCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("iceconomy.admin")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length == 1 && (args[0].equalsIgnoreCase("place") || args[0].equalsIgnoreCase("placen"))) {
            plugin.balboardService().place(player.getLocation());
            player.sendMessage(Texts.color("&aBalboard placed. It updates automatically."));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("remove")) {
            if (plugin.balboardService().removeNearest(player.getLocation())) {
                player.sendMessage(Texts.color("&aNearest balboard removed."));
            } else {
                player.sendMessage(Texts.color("&cNo balboard found nearby."));
            }
            return true;
        }
        player.sendMessage(Texts.color("&cUsage: /balboard <place|remove>"));
        return true;
    }
}
