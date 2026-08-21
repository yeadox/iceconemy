package de.ic.economy.shop;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ShopGui extends Gui {
    private final ICEconomyPlugin plugin;

    public ShopGui(ICEconomyPlugin plugin) {
        super(Texts.color(plugin.guiPrefix() + "&6&lShop"), 3);
        this.plugin = plugin;
        int[] slots = {11, 13, 15};
        int index = 0;
        for (ShopCategory category : plugin.shopService().categories()) {
            int slot = slots[Math.min(index, slots.length - 1)];
            button(slot, new ItemBuilder(category.icon())
                    .name(category.title())
                    .lore("&8Donut Style",
                            "",
                            "&7Items: &f" + category.items().size(),
                            "&eClick to open")
                    .flags()
                    .build(), event -> new ShopCategoryGui(plugin, category, 0).open((Player) event.getWhoClicked()));
            index++;
        }
        set(22, new ItemBuilder(Material.SUNFLOWER)
                .name("&e&lServer Shop")
                .lore("&7Fixed buy prices.",
                        "&7Sell worth stays separate.",
                        "",
                        "&6AH and Orders use free prices.")
                .build());
    }
}
