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
import org.bukkit.inventory.ItemStack;

public class OrderItemSelectGui extends Gui {
    private static final int[] SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44
    };

    public OrderItemSelectGui(ICEconomyPlugin plugin, Player player, int amount, double priceEach, String query, int page) {
        super(Texts.color(plugin.guiPrefix() + "&d&lOrder Item"), 6);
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
                    .lore("&8Buy Order",
                            "",
                            "&7Amount: &f" + amount,
                            "&7Each: &e" + Texts.shortMoney(priceEach, plugin.currencySymbol()),
                            "&7Total: &a" + Texts.shortMoney(amount * priceEach, plugin.currencySymbol()),
                            "",
                            "&eClick to create")
                    .flags()
                    .build(), event -> create(plugin, (Player) event.getWhoClicked(), material, amount, priceEach));
        }
        set(49, new ItemBuilder(Material.SPYGLASS)
                .name("&d&lItem Search")
                .lore("&7Filter: &f" + (query == null || query.isBlank() ? "all items" : query),
                        "&7Items: &f" + materials.size(),
                        "",
                        "&7Command:",
                        "&f/orders browse <menge> <preis> <suche>")
                .build());
        if (page > 0) {
            button(48, new ItemBuilder(Material.SPECTRAL_ARROW).name("&ePrevious Page").build(),
                    event -> new OrderItemSelectGui(plugin, (Player) event.getWhoClicked(), amount, priceEach, query, page - 1)
                            .open((Player) event.getWhoClicked()));
        }
        if (start + SLOTS.length < materials.size()) {
            button(53, new ItemBuilder(Material.SPECTRAL_ARROW).name("&eNext Page").build(),
                    event -> new OrderItemSelectGui(plugin, (Player) event.getWhoClicked(), amount, priceEach, query, page + 1)
                            .open((Player) event.getWhoClicked()));
        }
        button(45, new ItemBuilder(Material.ARROW).name("&eBack").build(),
                event -> new OrdersGui(plugin, 0).open((Player) event.getWhoClicked()));
    }

    public static boolean create(ICEconomyPlugin plugin, Player player, Material material, int amount, double priceEach) {
        if (material == null || material == Material.AIR || !material.isItem()) {
            player.sendMessage(Texts.color("&cThis item cannot be used for orders."));
            return false;
        }
        double total = amount * priceEach;
        if (!plugin.balanceService().withdraw(player.getUniqueId(), total)) {
            player.sendMessage(Texts.color("&cYou do not have enough money for this order."));
            return false;
        }
        ItemStack item = new ItemStack(material, 1);
        Order order = plugin.orderService().add(player.getUniqueId(), player.getName(), item, amount, priceEach);
        player.closeInventory();
        player.sendMessage(Texts.color("&aOrder created: &f" + amount + "x "
                + Texts.humanMaterial(material.name()) + " &7for &e"
                + Texts.shortMoney(priceEach, plugin.currencySymbol()) + " each &8ID " + order.id()));
        return true;
    }
}
