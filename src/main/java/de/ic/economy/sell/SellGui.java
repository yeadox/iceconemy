package de.ic.economy.sell;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.InventoryUtil;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;

public class SellGui extends Gui {
    private static final int SELL_BUTTON = 53;

    private final ICEconomyPlugin plugin;
    private boolean selling;

    public SellGui(ICEconomyPlugin plugin, Player player) {
        super(Texts.color(plugin.guiPrefix() + "&a&lSell"), 6);
        this.plugin = plugin;
        refreshButton();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        int rawSlot = event.getRawSlot();
        if (rawSlot == SELL_BUTTON) {
            event.setCancelled(true);
            sellDeposited((Player) event.getWhoClicked());
            return;
        }
        if (rawSlot >= 0 && rawSlot < getInventory().getSize()) {
            event.setCancelled(rawSlot == SELL_BUTTON);
            scheduleRefresh();
            return;
        }
        if (event.isShiftClick()) {
            event.setCancelled(true);
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) {
                ItemStack moving = event.getCurrentItem().clone();
                int moved = moveIntoSellSlots(moving);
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
            if (slot == SELL_BUTTON) {
                event.setCancelled(true);
                return;
            }
        }
        event.setCancelled(false);
        scheduleRefresh();
    }

    @Override
    public void handleClose(InventoryCloseEvent event) {
        if (selling) {
            return;
        }
        Player player = (Player) event.getPlayer();
        SellScan sold = sellDeposited(player, true);
        for (int slot = 0; slot < SELL_BUTTON; slot++) {
            ItemStack stack = getInventory().getItem(slot);
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            getInventory().setItem(slot, null);
            InventoryUtil.giveOrDrop(player, stack);
        }
        player.updateInventory();
        if (sold.totalValue() > 0) {
            player.sendMessage(Texts.color("&aSold: &f" + sold.totalItems() + " items &7for &e"
                    + Texts.money(sold.totalValue(), plugin.currencySymbol())));
        }
    }

    public static void sellHand(ICEconomyPlugin plugin, Player player) {
        ItemStack stack = player.getInventory().getItemInMainHand();
        if (stack == null || stack.getType() == Material.AIR) {
            player.sendMessage(Texts.color("&cHold an item first."));
            return;
        }
        double total = stackWorth(plugin, stack);
        if (total <= 0) {
            player.sendMessage(Texts.color("&cThis item has no sell worth."));
            return;
        }
        int amount = stack.getAmount();
        Material material = stack.getType();
        player.getInventory().setItemInMainHand(null);
        plugin.balanceService().deposit(player.getUniqueId(), total);
        player.closeInventory();
        player.updateInventory();
        player.sendMessage(Texts.color("&aSold: &f" + amount + "x " + Texts.humanMaterial(material.name())
                + " &7for &e" + Texts.money(total, plugin.currencySymbol())));
    }

    public static void sellAll(ICEconomyPlugin plugin, Player player) {
        double total = 0;
        int items = 0;
        ItemStack[] contents = player.getInventory().getStorageContents();
        for (int i = 0; i < contents.length; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            double stackValue = stackWorth(plugin, stack);
            if (stackValue <= 0) {
                continue;
            }
            total += stackValue;
            items += stack.getAmount();
            contents[i] = null;
        }
        player.getInventory().setStorageContents(contents);
        if (total <= 0) {
            player.sendMessage(Texts.color("&cYou have no sellable items in your inventory."));
            return;
        }
        plugin.balanceService().deposit(player.getUniqueId(), total);
        player.closeInventory();
        player.updateInventory();
        player.sendMessage(Texts.color("&aSold: &f" + items + " items &7for &e"
                + Texts.money(total, plugin.currencySymbol())));
    }

    private SellScan sellDeposited(Player player, boolean closing) {
        double total = 0;
        int items = 0;
        for (int slot = 0; slot < SELL_BUTTON; slot++) {
            ItemStack stack = getInventory().getItem(slot);
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            double stackValue = stackWorth(plugin, stack);
            if (stackValue <= 0) {
                continue;
            }
            total += stackValue;
            items += stack.getAmount();
            getInventory().setItem(slot, null);
        }
        if (total <= 0) {
            if (!closing) {
                player.sendMessage(Texts.color("&cPut sellable items into the sell GUI."));
                refreshButton();
            }
            return new SellScan(0, 0);
        }
        selling = true;
        plugin.balanceService().deposit(player.getUniqueId(), total);
        selling = false;
        player.updateInventory();
        if (!closing) {
            player.sendMessage(Texts.color("&aSold: &f" + items + " items &7for &e"
                    + Texts.money(total, plugin.currencySymbol())));
            refreshButton();
        }
        return new SellScan(total, items);
    }

    private void sellDeposited(Player player) {
        sellDeposited(player, false);
    }

    private void refreshButton() {
        SellScan scan = scanDeposited();
        button(SELL_BUTTON, new ItemBuilder(Material.LIME_STAINED_GLASS_PANE)
                .name("&a&lSell")
                .lore("&7Payout: &e" + Texts.money(scan.totalValue(), plugin.currencySymbol()),
                        "&7Items: &f" + scan.totalItems(),
                        "",
                        "&eClick to sell",
                        "&7ESC sells the current contents too.")
                .build(), event -> sellDeposited((Player) event.getWhoClicked()));
    }

    private SellScan scanDeposited() {
        double total = 0;
        int totalItems = 0;
        for (int slot = 0; slot < SELL_BUTTON; slot++) {
            ItemStack stack = getInventory().getItem(slot);
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            double stackValue = stackWorth(plugin, stack);
            if (stackValue <= 0) {
                continue;
            }
            total += stackValue;
            totalItems += stack.getAmount();
        }
        return new SellScan(total, totalItems);
    }

    public static double stackWorth(ICEconomyPlugin plugin, ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR) {
            return 0;
        }
        double total = plugin.priceService().getSellWorth(stack.getType()) * enchantMultiplier(stack) * stack.getAmount();
        if (stack.getItemMeta() instanceof BlockStateMeta meta && meta.getBlockState() instanceof ShulkerBox shulkerBox) {
            double contents = 0;
            for (ItemStack inside : shulkerBox.getInventory().getContents()) {
                contents += stackWorth(plugin, inside);
            }
            total += contents * stack.getAmount();
        }
        return total;
    }

    private static double enchantMultiplier(ItemStack stack) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null || meta.getEnchants().isEmpty()) {
            return 1.0;
        }
        double score = 0;
        for (var entry : meta.getEnchants().entrySet()) {
            String key = entry.getKey().getKey().getKey();
            int level = Math.max(1, entry.getValue());
            score += level * enchantWeight(key);
        }
        return Math.min(10.0, 1.0 + score);
    }

    private static double enchantWeight(String key) {
        return switch (key) {
            case "mending", "infinity", "silk_touch", "channeling", "wind_burst" -> 1.4;
            case "sharpness", "efficiency", "fortune", "looting", "protection", "power", "unbreaking" -> 0.8;
            case "fire_aspect", "knockback", "sweeping_edge", "impaling", "quick_charge", "piercing",
                    "multishot", "density", "breach", "swift_sneak", "soul_speed", "frost_walker" -> 0.6;
            case "vanishing_curse", "binding_curse" -> 0.15;
            default -> 0.4;
        };
    }

    private int moveIntoSellSlots(ItemStack moving) {
        int original = moving.getAmount();
        for (int slot = 0; slot < SELL_BUTTON && moving.getAmount() > 0; slot++) {
            ItemStack existing = getInventory().getItem(slot);
            if (existing == null || existing.getType() == Material.AIR) {
                ItemStack placed = moving.clone();
                getInventory().setItem(slot, placed);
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

    private record SellScan(double totalValue, int totalItems) {
    }
}
