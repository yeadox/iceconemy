package de.ic.economy.sell;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class SellAxeListener implements Listener {
    private final ICEconomyPlugin plugin;

    public SellAxeListener(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockBreak(BlockBreakEvent event) {
        if (plugin.sellAxeService().isSellAxe(event.getPlayer().getInventory().getItemInMainHand())) {
            event.setCancelled(true);
            event.setDropItems(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !plugin.sellAxeService().isSellAxe(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);

        Action action = event.getAction();
        if (action != Action.LEFT_CLICK_BLOCK && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || !(block.getState() instanceof Chest chest)) {
            return;
        }
        sellChest(event, chest.getInventory());
    }

    private void sellChest(PlayerInteractEvent event, Inventory inventory) {
        double total = 0;
        int items = 0;
        ItemStack[] contents = inventory.getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack stack = contents[slot];
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }
            double worth = SellGui.stackWorth(plugin, stack);
            if (worth <= 0) {
                continue;
            }
            total += worth;
            items += stack.getAmount();
            contents[slot] = null;
        }
        if (total <= 0) {
            event.getPlayer().sendMessage(Texts.color("&cThis chest has no sellable items."));
            return;
        }
        inventory.setContents(contents);
        plugin.balanceService().deposit(event.getPlayer().getUniqueId(), total);
        event.getPlayer().sendMessage(Texts.color("&aSold chest contents: &f" + items + " items &7for &e"
                + Texts.money(total, plugin.currencySymbol())));
    }
}
