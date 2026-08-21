package de.ic.economy.orders;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.List;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class OrdersGui extends Gui {
    public enum View {
        ALL,
        MINE
    }

    private static final int[] SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44
    };

    public OrdersGui(ICEconomyPlugin plugin, int page) {
        this(plugin, page, View.ALL, null);
    }

    public OrdersGui(ICEconomyPlugin plugin, int page, View view, UUID viewerUuid) {
        super(Texts.color(plugin.guiPrefix() + "&d&lOrders"), 6);
        List<Order> orders = plugin.orderService().activeOrders();
        if (view == View.MINE && viewerUuid != null) {
            orders = orders.stream().filter(order -> order.buyerUuid().equals(viewerUuid)).toList();
        }
        int start = page * SLOTS.length;
        for (int i = 0; i < SLOTS.length && start + i < orders.size(); i++) {
            Order order = orders.get(start + i);
            button(SLOTS[i], display(order, plugin), event -> {
                Player player = (Player) event.getWhoClicked();
                if (player.getUniqueId().equals(order.buyerUuid())) {
                    new OrderOwnerGui(plugin, order).open(player);
                    return;
                }
                new OrderDeliverGui(plugin, order).open(player);
            });
        }
        button(49, new ItemBuilder(Material.WRITABLE_BOOK)
                .name("&d&lCreate Order")
                .lore("&7Set item, amount and price",
                        "&7fully inside the GUI.")
                .build(), event -> new OrderCreateGui(plugin, (Player) event.getWhoClicked()).open((Player) event.getWhoClicked()));
        button(46, new ItemBuilder(view == View.ALL ? Material.LIME_DYE : Material.GRAY_DYE)
                .name("&a&lAll Orders")
                .lore("&7Shows every active buy order.")
                .build(), event -> new OrdersGui(plugin, 0, View.ALL, ((Player) event.getWhoClicked()).getUniqueId())
                .open((Player) event.getWhoClicked()));
        button(47, new ItemBuilder(view == View.MINE ? Material.LIME_DYE : Material.GRAY_DYE)
                .name("&e&lMy Orders")
                .lore("&7Shows only your orders.",
                        "&7Click your order for owner options.")
                .build(), event -> new OrdersGui(plugin, 0, View.MINE, ((Player) event.getWhoClicked()).getUniqueId())
                .open((Player) event.getWhoClicked()));
        button(51, new ItemBuilder(Material.ENDER_CHEST)
                .name("&b&lPickups")
                .lore("&7Pending items: &f" + (viewerUuid == null ? "open to view" : plugin.orderDeliveryService().pendingItems(viewerUuid)),
                        "&7Open your delivery pickup GUI.")
                .build(), event -> new OrderPickupGui(plugin, (Player) event.getWhoClicked(), 0).open((Player) event.getWhoClicked()));
        if (page > 0) {
            button(45, new ItemBuilder(Material.SPECTRAL_ARROW).name("&ePrevious Page").build(),
                    event -> new OrdersGui(plugin, page - 1, view, viewerUuid).open((Player) event.getWhoClicked()));
        }
        if (start + SLOTS.length < orders.size()) {
            button(53, new ItemBuilder(Material.SPECTRAL_ARROW).name("&eNext Page").build(),
                    event -> new OrdersGui(plugin, page + 1, view, viewerUuid).open((Player) event.getWhoClicked()));
        }
    }

    private ItemStack display(Order order, ICEconomyPlugin plugin) {
        ItemStack item = order.item().clone();
        item.setAmount(Math.min(64, order.remainingAmount()));
        org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String name = meta.hasDisplayName() ? meta.getDisplayName() : "&f&l" + Texts.humanMaterial(item.getType().name());
            meta.setDisplayName(Texts.color(name));
            meta.setLore(List.of(
                    Texts.color("&8Buy Order"),
                    Texts.color(""),
                    Texts.color("&7Buyer: &f" + order.buyerName()),
                    Texts.color("&7Requested: &f" + order.remainingAmount() + "/" + order.totalAmount()),
                    Texts.color("&7Each: &e" + Texts.shortMoney(order.priceEach(), plugin.currencySymbol())),
                    Texts.color("&7Pool: &a" + Texts.shortMoney(order.remainingAmount() * order.priceEach(), plugin.currencySymbol())),
                    Texts.color("&7ID: &8" + order.id()),
                    Texts.color(""),
                    Texts.color("&eClick to deliver"),
                    Texts.color("&7Your order: owner menu")
            ));
            item.setItemMeta(meta);
        }
        return item;
    }
}
