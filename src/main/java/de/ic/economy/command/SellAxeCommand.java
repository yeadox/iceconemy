package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.InventoryUtil;
import de.ic.economy.util.Texts;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SellAxeCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public SellAxeCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.isOp() && !player.hasPermission("iceconomy.admin")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("get")) {
            InventoryUtil.giveOrDrop(player, plugin.sellAxeService().create());
            player.sendMessage(Texts.color("&aYou received a Sell Axe."));
            return true;
        }
        player.sendMessage(Texts.color("&cUsage: /sellaxe get"));
        return true;
    }
}
