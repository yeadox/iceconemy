package de.ic.economy.orders;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class OrderOwnerGui extends Gui {
    public OrderOwnerGui(ICEconomyPlugin plugin, Order order) {
        super(Texts.color(plugin.guiPrefix() + "&d&lYour Order"), 3);
        set(13, new ItemBuilder(order.item())
                .name("&f&l" + Texts.humanMaterial(order.item().getType().name()))
                .lore("&8Buy Order",
                        "",
                        "&7Remaining: &f" + order.remainingAmount() + "/" + order.totalAmount(),
                        "&7Each: &e" + Texts.shortMoney(order.priceEach(), plugin.currencySymbol()),
                        "&7Reserved: &a" + Texts.shortMoney(order.remainingAmount() * order.priceEach(), plugin.currencySymbol()))
                .flags()
                .build());
        button(11, new ItemBuilder(Material.RED_STAINED_GLASS_PANE)
                .name("&c&lCancel Order")
                .lore("&7Refunds the remaining reserved money.")
                .build(), event -> cancel(plugin, (Player) event.getWhoClicked(), order));
        button(15, new ItemBuilder(Material.CHEST)
                .name("&a&lOpen Pickups")
                .lore("&7Pending items: &f" + plugin.orderDeliveryService().pendingItems(order.buyerUuid()),
                        "&7Take items manually or collect pages.")
                .build(), event -> new OrderPickupGui(plugin, (Player) event.getWhoClicked(), 0).open((Player) event.getWhoClicked()));
    }

    private void cancel(ICEconomyPlugin plugin, Player player, Order order) {
        Order current = plugin.orderService().find(order.id()).orElse(null);
        if (current == null || !current.buyerUuid().equals(player.getUniqueId())) {
            player.sendMessage(Texts.color("&cThis order no longer exists."));
            player.closeInventory();
            return;
        }
        if (plugin.orderService().remove(current.id())) {
            double refund = current.remainingAmount() * current.priceEach();
            plugin.balanceService().deposit(player.getUniqueId(), refund);
            player.closeInventory();
            player.sendMessage(Texts.color("&aOrder cancelled. Refunded: &e"
                    + Texts.shortMoney(refund, plugin.currencySymbol())));
        }
    }
}
