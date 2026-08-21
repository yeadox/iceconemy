package de.ic.economy.auction;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.ConfirmGui;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.InventoryUtil;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class AuctionGui extends Gui {
    private static final int[] SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44
    };

    public AuctionGui(ICEconomyPlugin plugin, int page) {
        super(Texts.color(plugin.guiPrefix() + "&6&lAuction House"), 6);
        List<AuctionListing> listings = plugin.auctionService().activeListings();
        int start = page * SLOTS.length;
        for (int i = 0; i < SLOTS.length && start + i < listings.size(); i++) {
            AuctionListing listing = listings.get(start + i);
            button(SLOTS[i], display(listing, plugin), event -> {
                Player player = (Player) event.getWhoClicked();
                if (player.getUniqueId().equals(listing.sellerUuid())) {
                    new ConfirmGui("&6Cancel Listing", () -> cancelOwn(plugin, player, listing),
                            () -> new AuctionGui(plugin, page).open(player)).open(player);
                    return;
                }
                new ConfirmGui("&6AH Purchase", () -> buy(plugin, player, listing),
                        () -> new AuctionGui(plugin, page).open(player)).open(player);
            });
        }
        button(49, new ItemBuilder(Material.GOLD_INGOT)
                .name("&e&lCreate Listing")
                .lore("&7Hold an item",
                        "&7and set the price in the GUI.")
                .build(), event -> new AuctionCreateGui(plugin, (Player) event.getWhoClicked()).open((Player) event.getWhoClicked()));
        if (page > 0) {
            button(45, new ItemBuilder(Material.SPECTRAL_ARROW).name("&ePrevious Page").build(),
                    event -> new AuctionGui(plugin, page - 1).open((Player) event.getWhoClicked()));
        }
        if (start + SLOTS.length < listings.size()) {
            button(53, new ItemBuilder(Material.SPECTRAL_ARROW).name("&eNext Page").build(),
                    event -> new AuctionGui(plugin, page + 1).open((Player) event.getWhoClicked()));
        }
    }

    private ItemStack display(AuctionListing listing, ICEconomyPlugin plugin) {
        ItemStack item = listing.item().clone();
        org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String name = meta.hasDisplayName() ? meta.getDisplayName() : "&f&l" + Texts.humanMaterial(item.getType().name());
            meta.setDisplayName(Texts.color(name));
            meta.setLore(List.of(
                    Texts.color("&8Auction Listing"),
                    Texts.color(""),
                    Texts.color("&7Seller: &f" + listing.sellerName()),
                    Texts.color("&7Price: &e" + Texts.shortMoney(listing.price(), plugin.currencySymbol())),
                    Texts.color("&7ID: &8" + listing.id()),
                    Texts.color(""),
                    Texts.color("&eOther listing: buy"),
                    Texts.color("&6Your listing: cancel")
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean cancelOwn(ICEconomyPlugin plugin, Player player, AuctionListing listing) {
        AuctionListing current = plugin.auctionService().find(listing.id()).orElse(null);
        if (current == null) {
            player.sendMessage(Texts.color("&cThis listing no longer exists."));
            return false;
        }
        if (!current.sellerUuid().equals(player.getUniqueId()) && !player.hasPermission("iceconomy.admin")) {
            player.sendMessage(Texts.color("&cThis is not your listing."));
            return false;
        }
        if (!plugin.auctionService().remove(current.id())) {
            player.sendMessage(Texts.color("&cThis listing could not be cancelled."));
            return false;
        }
        InventoryUtil.giveOrDrop(player, current.item());
        player.closeInventory();
        player.updateInventory();
        player.sendMessage(Texts.color("&aListing cancelled: &f" + current.item().getAmount() + "x "
                + Texts.humanMaterial(current.item().getType().name())));
        return true;
    }

    private void buy(ICEconomyPlugin plugin, Player buyer, AuctionListing listing) {
        if (plugin.auctionService().find(listing.id()).isEmpty()) {
            buyer.sendMessage(Texts.color("&cThis listing no longer exists."));
            return;
        }
        if (!plugin.balanceService().withdraw(buyer.getUniqueId(), listing.price())) {
            buyer.sendMessage(Texts.color("&cYou do not have enough money."));
            return;
        }
        double fee = listing.price() * (plugin.auctionService().feePercent() / 100.0);
        if (!plugin.auctionService().remove(listing.id())) {
            plugin.balanceService().deposit(buyer.getUniqueId(), listing.price());
            buyer.sendMessage(Texts.color("&cThis listing no longer exists."));
            return;
        }
        double sellerPayout = listing.price() - fee;
        plugin.balanceService().deposit(listing.sellerUuid(), sellerPayout);
        InventoryUtil.giveOrDrop(buyer, listing.item());
        buyer.sendMessage(Texts.color("&aBought for &e" + Texts.shortMoney(listing.price(), plugin.currencySymbol())));
        Player seller = org.bukkit.Bukkit.getPlayer(listing.sellerUuid());
        if (seller != null) {
            seller.sendMessage(Texts.color("&aYour AH listing sold: &f" + listing.item().getAmount() + "x "
                    + Texts.humanMaterial(listing.item().getType().name()) + " &7for &e"
                    + Texts.shortMoney(sellerPayout, plugin.currencySymbol()) + " &8(after fee)"));
        }
    }
}
