package de.ic.economy.orders;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class OrderMaterialPickerGui extends Gui {
    private static final int[] SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44
    };

    public OrderMaterialPickerGui(ICEconomyPlugin plugin, Material selected, int amount, double priceEach, String query, int page) {
        super(Texts.color(plugin.guiPrefix() + "&d&lChoose Item"), 6);
        List<Material> materials = Arrays.stream(Material.values())
                .filter(Material::isItem)
                .filter(material -> material != Material.AIR)
                .filter(material -> query == null || query.isBlank()
                        || material.name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(Material::name))
                .toList();
        int start = page * SLOTS.length;
        for (int i = 0; i < SLOTS.length && start + i < materials.size(); i++) {
            Material material = materials.get(start + i);
            button(SLOTS[i], new ItemBuilder(material)
                    .name("&f&l" + Texts.humanMaterial(material.name()))
                    .lore("&7Click to select.")
                    .flags()
                    .build(), event -> new OrderCreateGui(plugin, material, amount, priceEach).open((Player) event.getWhoClicked()));
        }
        set(49, new ItemBuilder(Material.SPYGLASS)
                .name("&d&lItem Picker")
                .lore("&7Items: &f" + materials.size(),
                        "&7Command search is optional:",
                        "&f/orders browse 64 250 diamond")
                .build());
        button(45, new ItemBuilder(Material.ARROW).name("&eBack").build(),
                event -> new OrderCreateGui(plugin, selected, amount, priceEach).open((Player) event.getWhoClicked()));
        if (page > 0) {
            button(48, new ItemBuilder(Material.SPECTRAL_ARROW).name("&ePrevious Page").build(),
                    event -> new OrderMaterialPickerGui(plugin, selected, amount, priceEach, query, page - 1)
                            .open((Player) event.getWhoClicked()));
        }
        if (start + SLOTS.length < materials.size()) {
            button(53, new ItemBuilder(Material.SPECTRAL_ARROW).name("&eNext Page").build(),
                    event -> new OrderMaterialPickerGui(plugin, selected, amount, priceEach, query, page + 1)
                            .open((Player) event.getWhoClicked()));
        }
    }
}
