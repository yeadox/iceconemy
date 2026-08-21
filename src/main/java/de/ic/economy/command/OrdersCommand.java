package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.orders.Order;
import de.ic.economy.orders.OrderCreateGui;
import de.ic.economy.orders.OrderItemSelectGui;
import de.ic.economy.orders.OrderPickupGui;
import de.ic.economy.orders.OrdersGui;
import de.ic.economy.util.Texts;
import java.util.Arrays;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class OrdersCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public OrdersCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("iceconomy.orders")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length >= 3 && args[0].equalsIgnoreCase("create")) {
            if (args.length >= 4) {
                createMaterial(player, args[1], args[2], args[3]);
            } else {
                createHand(player, args[1], args[2]);
            }
            return true;
        }
        if (args.length >= 3 && args[0].equalsIgnoreCase("browse")) {
            browse(player, args);
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("collect")) {
            new OrderPickupGui(plugin, player, 0).open(player);
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("mine")) {
            new OrdersGui(plugin, 0, OrdersGui.View.MINE, player.getUniqueId()).open(player);
            return true;
        }
        new OrdersGui(plugin, 0).open(player);
        return true;
    }

    private void createHand(Player player, String rawAmount, String rawPrice) {
        int amount;
        try {
            amount = Integer.parseInt(rawAmount);
        } catch (NumberFormatException exception) {
            player.sendMessage(Texts.color("&cUsage: /orders create <amount> <priceEach>"));
            return;
        }
        Double priceEach = Texts.parseMoney(rawPrice);
        if (amount <= 0 || priceEach == null || priceEach <= 0) {
            player.sendMessage(Texts.color("&cUsage: /orders create <amount> <priceEach>"));
            return;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType() == Material.AIR) {
            player.sendMessage(Texts.color("&cHold the target item first."));
            return;
        }
        double total = amount * priceEach;
        if (!plugin.balanceService().withdraw(player.getUniqueId(), total)) {
            player.sendMessage(Texts.color("&cYou do not have enough money for this order."));
            return;
        }
        Order order = plugin.orderService().add(player.getUniqueId(), player.getName(), hand, amount, priceEach);
        player.sendMessage(Texts.color("&aOrder created: &f" + amount + "x "
                + Texts.humanMaterial(hand.getType().name()) + " &7for &e"
                + Texts.shortMoney(priceEach, plugin.currencySymbol()) + " each &8ID " + order.id()));
    }

    private void createMaterial(Player player, String rawMaterial, String rawAmount, String rawPrice) {
        Material material = Material.matchMaterial(rawMaterial);
        if (material == null || material == Material.AIR || !material.isItem()) {
            player.sendMessage(Texts.color("&cItem not found. Example: /orders create diamond 64 250"));
            return;
        }
        Integer amount = parseAmount(player, rawAmount);
        Double priceEach = Texts.parseMoney(rawPrice);
        if (amount == null || amount <= 0 || priceEach == null || priceEach <= 0) {
            player.sendMessage(Texts.color("&cUsage: /orders create <item> <amount> <priceEach>"));
            return;
        }
        OrderItemSelectGui.create(plugin, player, material, amount, priceEach);
    }

    private void browse(Player player, String[] args) {
        Integer amount = parseAmount(player, args[1]);
        Double priceEach = Texts.parseMoney(args[2]);
        if (amount == null || amount <= 0 || priceEach == null || priceEach <= 0) {
            player.sendMessage(Texts.color("&cUsage: /orders browse <amount> <priceEach> [search]"));
            return;
        }
        String query = args.length >= 4 ? String.join("_", Arrays.copyOfRange(args, 3, args.length)) : "";
        boolean opened = de.ic.economy.orders.SeleneItemSearchBridge.open(player, query, material ->
                new OrderCreateGui(plugin, material, amount, priceEach).open(player));
        if (!opened) {
            new OrderItemSelectGui(plugin, player, amount, priceEach, query, 0).open(player);
        }
    }

    private Integer parseAmount(Player player, String rawAmount) {
        try {
            return Integer.parseInt(rawAmount);
        } catch (NumberFormatException exception) {
            player.sendMessage(Texts.color("&cAmount must be a whole number."));
            return null;
        }
    }
}
