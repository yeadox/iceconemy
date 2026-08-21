package de.ic.economy.command;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.auction.AuctionGui;
import de.ic.economy.auction.AuctionListing;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class AuctionCommand implements CommandExecutor {
    private final ICEconomyPlugin plugin;

    public AuctionCommand(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("iceconomy.ah")) {
            player.sendMessage(Texts.color("&cNo permission."));
            return true;
        }
        if (args.length >= 2 && args[0].equalsIgnoreCase("sell")) {
            sell(player, args[1]);
            return true;
        }
        if (args.length >= 2 && (args[0].equalsIgnoreCase("cancel") || args[0].equalsIgnoreCase("remove"))) {
            cancel(player, args[1]);
            return true;
        }
        new AuctionGui(plugin, 0).open(player);
        return true;
    }

    private void sell(Player player, String rawPrice) {
        Double price = Texts.parseMoney(rawPrice);
        if (price == null || price <= 0) {
            player.sendMessage(Texts.color("&cUsage: /ah sell <price>"));
            return;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType() == Material.AIR || hand.getAmount() <= 0) {
            player.sendMessage(Texts.color("&cHold an item first."));
            return;
        }
        ItemStack listingItem = hand.clone();
        player.getInventory().setItemInMainHand(null);
        AuctionListing listing = plugin.auctionService().add(player.getUniqueId(), player.getName(), listingItem, price);
        player.sendMessage(Texts.color("&aListing created: &f" + listingItem.getAmount() + "x "
                + Texts.humanMaterial(listingItem.getType().name()) + " &7for &e"
                + Texts.shortMoney(price, plugin.currencySymbol()) + " &8ID " + listing.id()));
    }

    private void cancel(Player player, String id) {
        AuctionListing listing = plugin.auctionService().find(id).orElse(null);
        if (listing == null) {
            player.sendMessage(Texts.color("&cListing not found."));
            return;
        }
        AuctionGui.cancelOwn(plugin, player, listing);
    }
}
