package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class WorthCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public WorthCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("iceconomy.admin")) {
            sender.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("hand") && sender instanceof Player player) {
            Double price = Texts.parseMoney(args[1]);
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (price == null || hand.getType() == Material.AIR) {
                player.sendMessage(Texts.color("&cUsage: /worth hand <price>"));
                return true;
            }
            plugin.priceService().setSellWorth(hand.getType(), price);
            player.sendMessage(Texts.color("&aWorth set: &f" + hand.getType().name() + " &7= &e"
                    + Texts.shortMoney(price, plugin.currencySymbol())));
            return true;
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            Material material = Material.matchMaterial(args[1]);
            Double price = Texts.parseMoney(args[2]);
            if (material == null || price == null) {
                sender.sendMessage(Texts.color("&cUsage: /worth set <material> <price>"));
                return true;
            }
            plugin.priceService().setSellWorth(material, price);
            sender.sendMessage(Texts.color("&aWorth set: &f" + material.name() + " &7= &e"
                    + Texts.shortMoney(price, plugin.currencySymbol())));
            return true;
        }
        sender.sendMessage(Texts.color("&eWorth Commands:"));
        sender.sendMessage(Texts.color("&7/worth hand <price>"));
        sender.sendMessage(Texts.color("&7/worth set <material> <price>"));
        return true;
    }
}
