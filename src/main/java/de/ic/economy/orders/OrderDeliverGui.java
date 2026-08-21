package de.ic.economy.orders;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.InventoryUtil;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class OrderDeliverGui extends Gui {
    private static final int DELIVER_BUTTON = 53;

    private final ICEconomyPlugin plugin;
    private final String orderId;
    private boolean delivering;

    public OrderDeliverGui(ICEconomyPlugin plugin, Order order) {
        super(Texts.color(plugin.guiPrefix() + "&d&lDeliver Order"), 6);
        this.plugin = plugin;
        this.orderId = order.id();
        refreshButton();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int rawSlot = event.getRawSlot();
        if (rawSlot == DELIVER_BUTTON) {
            event.setCancelled(true);
            deliver((Player) event.getWhoClicked());
            return;
        }
        if (rawSlot >= 0 && rawSlot < getInventory().getSize()) {
            event.setCancelled(rawSlot == DELIVER_BUTTON);
            scheduleRefresh();
            return;
        }
        if (event.isShiftClick()) {
            event.setCancelled(true);
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) {
                ItemStack moving = event.getCurrentItem().clone();
                int moved = moveIntoDepositSlots(moving);
                if (moved > 0) {
                    event.getCurrentItem().setAmount(event.getCurrentItem().getAmount() - moved);
                    if (event.getCurrentItem().getAmount() <= 0) {
                        event.setCurrentItem(null);
                    }
                    scheduleRefresh();
                }
            }
        } else {
            event.setCancelled(false);
            scheduleRefresh();
        }
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
        Set<Integer> rawSlots = event.getRawSlots();
        for (int slot : rawSlots) {
            if (slot == DELIVER_BUTTON) {
                event.setCancelled(true);
                return;
            }
        }
        event.setCancelled(false);
        scheduleRefresh();
    }

    @Override
    public void handleClose(InventoryCloseEvent event) {
        if (delivering) {
            return;
        }
        Player player = (Player) event.getPlayer();
        for (int slot = 0; slot < DELIVER_BUTTON; slot++) {
            ItemStack stack = getInventory().getItem(slot);
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            getInventory().setItem(slot, null);
            InventoryUtil.giveOrDrop(player, stack);
        }
        player.updateInventory();
    }

    private void deliver(Player player) {
        Order order = plugin.orderService().find(orderId).orElse(null);
        if (order == null) {
            player.sendMessage(Texts.color("&cThis order no longer exists."));
            player.closeInventory();
            return;
        }
        DeliveryScan scan = scan(order);
        if (scan.items() <= 0) {
            player.sendMessage(Texts.color("&cPut the requested item into this delivery GUI."));
            refreshButton();
            return;
        }
        int delivered = removeMatching(order.item(), scan.items());
        if (delivered <= 0) {
            refreshButton();
            return;
        }
        double payout = delivered * order.priceEach();
        delivering = true;
        plugin.balanceService().deposit(player.getUniqueId(), payout);
        plugin.orderDeliveryService().add(order.buyerUuid(), order.item(), delivered);
        plugin.orderService().update(order.withRemaining(order.remainingAmount() - delivered));
        delivering = false;

        Player buyer = Bukkit.getPlayer(order.buyerUuid());
        if (buyer != null) {
            buyer.sendMessage(Texts.color("&a" + player.getName() + " delivered &f" + delivered
                    + " items &ato one of your orders."));
        }
        player.sendMessage(Texts.color("&aYou delivered &f" + delivered + " items &7for &e"
                + Texts.shortMoney(payout, plugin.currencySymbol())));
        player.updateInventory();
        if (order.remainingAmount() - delivered <= 0) {
            player.sendMessage(Texts.color("&aOrder completed."));
            player.closeInventory();
            return;
        }
        refreshButton();
    }

    private void refreshButton() {
        Order order = plugin.orderService().find(orderId).orElse(null);
        if (order == null) {
            button(DELIVER_BUTTON, new ItemBuilder(Material.BARRIER)
                    .name("&c&lOrder gone")
                    .lore("&7This order no longer exists.")
                    .build(), event -> ((Player) event.getWhoClicked()).closeInventory());
            return;
        }
        DeliveryScan scan = scan(order);
        button(DELIVER_BUTTON, new ItemBuilder(Material.LIME_STAINED_GLASS_PANE)
                .name("&a&lDeliver")
                .lore("&7Requested: &f" + Texts.humanMaterial(order.item().getType().name()),
                        "&7Remaining: &f" + order.remainingAmount(),
                        "&7Ready: &f" + scan.items(),
                        "&7Payout: &e" + Texts.shortMoney(scan.payout(), plugin.currencySymbol()),
                        "",
                        "&eClick to deliver",
                        "&7The GUI stays open.")
                .build(), event -> deliver((Player) event.getWhoClicked()));
    }

    private DeliveryScan scan(Order order) {
        int items = 0;
        for (int slot = 0; slot < DELIVER_BUTTON; slot++) {
            ItemStack stack = getInventory().getItem(slot);
            if (stack == null || stack.getType() == Material.AIR || !stack.isSimilar(order.item())) {
                continue;
            }
            items += stack.getAmount();
        }
        int payable = Math.min(items, order.remainingAmount());
        return new DeliveryScan(payable, payable * order.priceEach());
    }

    private int removeMatching(ItemStack wanted, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < DELIVER_BUTTON && remaining > 0; slot++) {
            ItemStack stack = getInventory().getItem(slot);
            if (stack == null || !stack.isSimilar(wanted)) {
                continue;
            }
            int take = Math.min(stack.getAmount(), remaining);
            stack.setAmount(stack.getAmount() - take);
            remaining -= take;
            if (stack.getAmount() <= 0) {
                getInventory().setItem(slot, null);
            }
        }
        return amount - remaining;
    }

    private int moveIntoDepositSlots(ItemStack moving) {
        int original = moving.getAmount();
        for (int slot = 0; slot < DELIVER_BUTTON && moving.getAmount() > 0; slot++) {
            ItemStack existing = getInventory().getItem(slot);
            if (existing == null || existing.getType() == Material.AIR) {
                getInventory().setItem(slot, moving.clone());
                moving.setAmount(0);
                break;
            }
            if (!existing.isSimilar(moving) || existing.getAmount() >= existing.getMaxStackSize()) {
                continue;
            }
            int room = existing.getMaxStackSize() - existing.getAmount();
            int moved = Math.min(room, moving.getAmount());
            existing.setAmount(existing.getAmount() + moved);
            moving.setAmount(moving.getAmount() - moved);
        }
        return original - moving.getAmount();
    }

    private void scheduleRefresh() {
        Bukkit.getScheduler().runTaskLater(plugin, this::refreshButton, 1L);
        Bukkit.getScheduler().runTaskLater(plugin, this::refreshButton, 2L);
    }

    private record DeliveryScan(int items, double payout) {
    }
}
