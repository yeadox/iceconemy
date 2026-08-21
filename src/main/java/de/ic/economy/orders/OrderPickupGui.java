package de.ic.economy.orders;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.InventoryUtil;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

public class OrderPickupGui extends Gui {
    private static final int[] ITEM_SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44
    };

    private final ICEconomyPlugin plugin;
    private final Player viewer;
    private final List<ItemStack> sourceItems;
    private final int page;
    private boolean saving = true;

    public OrderPickupGui(ICEconomyPlugin plugin, Player viewer, int page) {
        super(Texts.color(plugin.guiPrefix() + "&a&lOrder Pickups"), 6);
        this.plugin = plugin;
        this.viewer = viewer;
        this.page = page;
        List<OrderDeliveryService.DeliveryEntry> entries = plugin.orderDeliveryService().entries(viewer.getUniqueId());
        this.sourceItems = entries.stream().map(entry -> entry.item().clone()).toList();
        int start = page * ITEM_SLOTS.length;
        for (int i = 0; i < ITEM_SLOTS.length && start + i < sourceItems.size(); i++) {
            set(ITEM_SLOTS[i], sourceItems.get(start + i));
        }
        button(49, new ItemBuilder(Material.ENDER_CHEST)
                .name("&a&lCollect Page")
                .lore("&7Moves this page into your inventory.",
                        "&7Drops overflow at your feet.")
                .build(), event -> collectPage((Player) event.getWhoClicked()));
        if (page > 0) {
            button(45, new ItemBuilder(Material.SPECTRAL_ARROW).name("&ePrevious Page").build(),
                    event -> switchPage((Player) event.getWhoClicked(), page - 1));
        }
        if (start + ITEM_SLOTS.length < sourceItems.size()) {
            button(53, new ItemBuilder(Material.SPECTRAL_ARROW).name("&eNext Page").build(),
                    event -> switchPage((Player) event.getWhoClicked(), page + 1));
        }
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int rawSlot = event.getRawSlot();
        if (rawSlot >= 0 && rawSlot < 45) {
            if (event.getCursor() != null && event.getCursor().getType() != Material.AIR) {
                event.setCancelled(true);
                return;
            }
            event.setCancelled(false);
            return;
        }
        if (rawSlot >= 45 && rawSlot < getInventory().getSize()) {
            super.handleClick(event);
            return;
        }
        if (event.isShiftClick()) {
            event.setCancelled(true);
            return;
        }
        event.setCancelled(false);
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
        for (int slot : event.getRawSlots()) {
            if (slot >= 0 && slot < getInventory().getSize()) {
                event.setCancelled(true);
                return;
            }
        }
        event.setCancelled(false);
    }

    @Override
    public void handleClose(InventoryCloseEvent event) {
        if (saving && event.getPlayer().getUniqueId().equals(viewer.getUniqueId())) {
            saveRemaining();
        }
    }

    private void collectPage(Player player) {
        for (int slot : ITEM_SLOTS) {
            ItemStack stack = getInventory().getItem(slot);
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            getInventory().setItem(slot, null);
            InventoryUtil.giveOrDrop(player, stack);
        }
        saveRemaining();
        player.updateInventory();
        player.sendMessage(Texts.color("&aCollected this pickup page."));
    }

    private void switchPage(Player player, int page) {
        saveRemaining();
        saving = false;
        new OrderPickupGui(plugin, player, page).open(player);
    }

    private void saveRemaining() {
        List<ItemStack> remaining = new ArrayList<>();
        int start = page * ITEM_SLOTS.length;
        for (int i = 0; i < start && i < sourceItems.size(); i++) {
            remaining.add(sourceItems.get(i).clone());
        }
        for (int slot : ITEM_SLOTS) {
            ItemStack stack = getInventory().getItem(slot);
            if (stack != null && stack.getType() != Material.AIR) {
                remaining.add(stack.clone());
            }
        }
        int after = start + ITEM_SLOTS.length;
        for (int i = after; i < sourceItems.size(); i++) {
            remaining.add(sourceItems.get(i).clone());
        }
        plugin.orderDeliveryService().replace(viewer.getUniqueId(), remaining);
    }
}
