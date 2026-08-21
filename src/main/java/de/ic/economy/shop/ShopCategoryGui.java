package de.ic.economy.shop;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.InventoryUtil;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

public class ShopCategoryGui extends Gui {
    private static final int[] ITEM_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };

    public ShopCategoryGui(ICEconomyPlugin plugin, ShopCategory category, int page) {
        super(Texts.color(plugin.guiPrefix() + category.title()), 5);
        List<ShopItem> items = category.items();
        int start = page * ITEM_SLOTS.length;
        for (int i = 0; i < ITEM_SLOTS.length && start + i < items.size(); i++) {
            ShopItem item = items.get(start + i);
            button(ITEM_SLOTS[i], new ItemBuilder(item.material())
                    .amount(item.amount())
                    .name("&f&l" + Texts.humanMaterial(item.material().name()))
                    .lore("&8Shop Item",
                            "",
                            "&7Amount: &f" + item.amount(),
                            "&7Price: &e" + Texts.money(item.buyPrice(), plugin.currencySymbol()),
                            "&7Sell-Worth: &a" + Texts.money(plugin.priceService().getSellWorth(item.material()) * item.amount(), plugin.currencySymbol()),
                            "",
                            "&eLeft click: buy",
                            "&6Shift click: buy 64")
                    .flags()
                    .build(), event -> buy(plugin, (Player) event.getWhoClicked(), item, event.isShiftClick()));
        }

        button(36, new ItemBuilder(Material.ARROW).name("&eBack").build(),
                event -> new ShopGui(plugin).open((Player) event.getWhoClicked()));
        if (page > 0) {
            button(39, new ItemBuilder(Material.SPECTRAL_ARROW).name("&ePrevious Page").build(),
                    event -> new ShopCategoryGui(plugin, category, page - 1).open((Player) event.getWhoClicked()));
        }
        if (start + ITEM_SLOTS.length < items.size()) {
            button(41, new ItemBuilder(Material.SPECTRAL_ARROW).name("&eNext Page").build(),
                    event -> new ShopCategoryGui(plugin, category, page + 1).open((Player) event.getWhoClicked()));
        }
    }

    private void buy(ICEconomyPlugin plugin, Player player, ShopItem item, boolean stackBuy) {
        int batches = stackBuy ? Math.max(1, 64 / item.amount()) : 1;
        int amount = item.amount() * batches;
        double price = item.buyPrice() * batches;
        if (!plugin.balanceService().withdraw(player.getUniqueId(), price)) {
            player.sendMessage(Texts.color("&cYou do not have enough money."));
            return;
        }
        InventoryUtil.giveOrDrop(player, createShopStack(item.material(), amount));
        player.sendMessage(Texts.color("&aBought: &f" + amount + "x " + Texts.humanMaterial(item.material().name())
                + " &7for &e" + Texts.money(price, plugin.currencySymbol())));
    }

    private ItemStack createShopStack(Material material, int amount) {
        ItemStack stack = new ItemStack(material, amount);
        if (material == Material.TIPPED_ARROW && stack.getItemMeta() instanceof PotionMeta meta) {
            meta.setBasePotionType(PotionType.SLOW_FALLING);
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
