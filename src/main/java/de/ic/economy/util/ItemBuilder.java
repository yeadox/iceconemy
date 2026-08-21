package de.ic.economy.util;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemBuilder {
    private final ItemStack stack;
    private final ItemMeta meta;

    public ItemBuilder(Material material) {
        this(new ItemStack(material));
    }

    public ItemBuilder(ItemStack base) {
        this.stack = base.clone();
        this.meta = this.stack.getItemMeta();
    }

    public ItemBuilder amount(int amount) {
        stack.setAmount(Math.max(1, Math.min(99, amount)));
        return this;
    }

    public ItemBuilder name(String name) {
        if (meta != null) {
            meta.setDisplayName(Texts.color(name));
        }
        return this;
    }

    public ItemBuilder lore(String... lines) {
        if (meta != null) {
            List<String> lore = new ArrayList<>();
            for (String line : lines) {
                lore.add(Texts.color(line));
            }
            meta.setLore(lore);
        }
        return this;
    }

    public ItemBuilder flags() {
        if (meta != null) {
            meta.addItemFlags(ItemFlag.values());
        }
        return this;
    }

    public ItemStack build() {
        if (meta != null) {
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
