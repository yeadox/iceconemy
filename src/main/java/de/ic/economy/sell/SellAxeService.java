package de.ic.economy.sell;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class SellAxeService {
    private final ICEconomyPlugin plugin;
    private final NamespacedKey key;

    public SellAxeService(ICEconomyPlugin plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "sell_axe");
    }

    public ItemStack create() {
        ItemStack item = new ItemBuilder(Material.NETHERITE_AXE)
                .name("&a&lSell Axe")
                .lore("&7Click a chest to sell",
                        "&7all sellable contents.",
                        "",
                        "&cThis axe cannot break blocks.")
                .flags()
                .build();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            meta.addEnchant(Enchantment.EFFICIENCY, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE);
            meta.setUnbreakable(true);
            meta.setLore(List.of(
                    Texts.color("&7Click a chest to sell"),
                    Texts.color("&7all sellable contents."),
                    Texts.color(""),
                    Texts.color("&cThis axe cannot break blocks.")
            ));
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isSellAxe(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_AXE || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }
}
