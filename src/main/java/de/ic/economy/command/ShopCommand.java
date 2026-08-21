package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.shop.ShopGui;
import de.ic.economy.util.Texts;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ShopCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public ShopCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("iceconomy.shop")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        plugin.balanceService().touch(player);
        new ShopGui(plugin).open(player);
        return true;
    }
}
