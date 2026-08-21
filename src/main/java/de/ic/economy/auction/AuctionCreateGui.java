package de.ic.economy.auction;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class AuctionCreateGui extends Gui {
    public AuctionCreateGui(ICEconomyPlugin plugin, Player player) {
        this(plugin, player.getInventory().getItemInMainHand(), 1_000);
    }

    public AuctionCreateGui(ICEconomyPlugin plugin, ItemStack item, double price) {
        super(Texts.color(plugin.guiPrefix() + "&6&lAH Listing"), 6);
        ItemStack safeItem = item == null || item.getType() == Material.AIR ? new ItemStack(Material.BARRIER) : item.clone();
        double safePrice = Math.max(1, price);

        set(13, new ItemBuilder(safeItem)
                .name(safeItem.getType() == Material.BARRIER ? "&c&lNo Item" : "&f&l" + Texts.humanMaterial(safeItem.getType().name()))
                .lore("&8Auction House",
                        "",
                        "&7Item aus deiner Main-Hand.",
                        "&7Price: &e" + Texts.shortMoney(safePrice, plugin.currencySymbol()),
                        "",
                        "&7To change the item, hold another",
                        "&7item and open this GUI again.")
                .flags()
                .build());

        button(19, new ItemBuilder(Material.REDSTONE).name("&c-10k").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), safePrice - 10_000));
        button(20, new ItemBuilder(Material.REDSTONE).name("&c-1k").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), safePrice - 1_000));
        button(21, new ItemBuilder(Material.REDSTONE).name("&c-100").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), safePrice - 100));
        button(22, new ItemBuilder(Material.OAK_SIGN)
                .name("&e&l" + Texts.shortMoney(safePrice, plugin.currencySymbol()))
                .lore("&7Listing price",
                        "",
                        "&eClick to type",
                        "&8Example: 300M")
                .build(), event -> openPriceSign(plugin, (Player) event.getWhoClicked(), safeItem, safePrice));
        button(23, new ItemBuilder(Material.EMERALD).name("&a+100").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), safePrice + 100));
        button(24, new ItemBuilder(Material.EMERALD).name("&a+1k").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), safePrice + 1_000));
        button(25, new ItemBuilder(Material.EMERALD).name("&a+10k").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), safePrice + 10_000));

        button(31, new ItemBuilder(Material.LIME_CONCRETE)
                .name("&a&lCreate Listing")
                .lore("&7Takes the item from your hand",
                        "&7and lists it in the AH.",
                        "",
                        "&7Price: &e" + Texts.shortMoney(safePrice, plugin.currencySymbol()))
                .build(), event -> create(plugin, (Player) event.getWhoClicked(), safePrice));
        button(45, new ItemBuilder(Material.ARROW).name("&eBack").build(),
                event -> new AuctionGui(plugin, 0).open((Player) event.getWhoClicked()));
    }

    private void reopen(ICEconomyPlugin plugin, Player player, double price) {
        new AuctionCreateGui(plugin, player.getInventory().getItemInMainHand(), Math.max(1, price)).open(player);
    }

    private void reopenWithItem(ICEconomyPlugin plugin, Player player, ItemStack item, double price) {
        new AuctionCreateGui(plugin, item, Math.max(1, price)).open(player);
    }

    private void openPriceSign(ICEconomyPlugin plugin, Player player, ItemStack item, double currentPrice) {
        plugin.signInputService().open(player, "AH Price", Texts.shortMoney(currentPrice, plugin.currencySymbol()), input -> {
            Double parsed = Texts.parseMoney(input);
            if (parsed == null || parsed <= 0) {
                player.sendMessage(Texts.color("&cPlease enter a valid price. Example: 300M"));
                reopenWithItem(plugin, player, item, currentPrice);
                return;
            }
            reopenWithItem(plugin, player, item, parsed);
        });
    }

    private void create(ICEconomyPlugin plugin, Player player, double price) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand == null || hand.getType() == Material.AIR) {
            player.sendMessage(Texts.color("&cHold an item first."));
            return;
        }
        ItemStack listingItem = hand.clone();
        player.getInventory().setItemInMainHand(null);
        AuctionListing listing = plugin.auctionService().add(player.getUniqueId(), player.getName(), listingItem, price);
        player.closeInventory();
        player.updateInventory();
        player.sendMessage(Texts.color("&aListing created: &f" + listingItem.getAmount() + "x "
                + Texts.humanMaterial(listingItem.getType().name()) + " &7for &e"
                + Texts.shortMoney(price, plugin.currencySymbol()) + " &8ID " + listing.id()));
    }
}
