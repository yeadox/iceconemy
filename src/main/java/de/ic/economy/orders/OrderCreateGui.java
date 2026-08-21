package de.ic.economy.orders;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class OrderCreateGui extends Gui {
    public OrderCreateGui(ICEconomyPlugin plugin, Player player) {
        this(plugin, initialMaterial(player), 64, initialPrice(plugin, initialMaterial(player)));
    }

    public OrderCreateGui(ICEconomyPlugin plugin, Material material, int amount, double priceEach) {
        super(Texts.color(plugin.guiPrefix() + "&d&lCreate Order"), 6);
        int safeAmount = Math.max(1, amount);
        double safePrice = Math.max(1, priceEach);

        button(4, new ItemBuilder(Material.SPYGLASS)
                .name("&d&lChoose Item")
                .lore("&7Opens Selene search.",
                        "&7Fallback: built-in search.")
                .build(), event -> openSearch(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice));

        set(13, new ItemBuilder(material)
                .name("&f&l" + Texts.humanMaterial(material.name()))
                .lore("&8Buy Order",
                        "",
                        "&7Amount: &f" + safeAmount,
                        "&7Each: &e" + Texts.shortMoney(safePrice, plugin.currencySymbol()),
                        "&7Total: &a" + Texts.shortMoney(safeAmount * safePrice, plugin.currencySymbol()))
                .flags()
                .build());

        button(19, new ItemBuilder(Material.RED_DYE).name("&c-64 Amount").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount - 64, safePrice));
        button(20, new ItemBuilder(Material.RED_DYE).name("&c-16 Amount").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount - 16, safePrice));
        button(21, new ItemBuilder(Material.RED_DYE).name("&c-1 Amount").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount - 1, safePrice));
        set(22, new ItemBuilder(Material.PAPER).name("&f&lAmount: &e" + safeAmount).build());
        button(23, new ItemBuilder(Material.LIME_DYE).name("&a+1 Amount").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount + 1, safePrice));
        button(24, new ItemBuilder(Material.LIME_DYE).name("&a+16 Amount").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount + 16, safePrice));
        button(25, new ItemBuilder(Material.LIME_DYE).name("&a+64 Amount").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount + 64, safePrice));

        button(28, new ItemBuilder(Material.REDSTONE).name("&c-1k Price").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice - 1000));
        button(29, new ItemBuilder(Material.REDSTONE).name("&c-100 Price").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice - 100));
        button(30, new ItemBuilder(Material.REDSTONE).name("&c-10 Price").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice - 10));
        button(31, new ItemBuilder(Material.OAK_SIGN)
                .name("&f&lPrice: &e" + Texts.shortMoney(safePrice, plugin.currencySymbol()))
                .lore("&7Price per item.",
                        "",
                        "&eClick to type",
                        "&8Example: 300M")
                .build(), event -> openPriceSign(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice));
        button(32, new ItemBuilder(Material.EMERALD).name("&a+10 Price").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice + 10));
        button(33, new ItemBuilder(Material.EMERALD).name("&a+100 Price").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice + 100));
        button(34, new ItemBuilder(Material.EMERALD).name("&a+1k Price").build(),
                event -> reopen(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice + 1000));

        button(36, new ItemBuilder(Material.ARROW).name("&eBack").build(),
                event -> new OrdersGui(plugin, 0).open((Player) event.getWhoClicked()));
        button(40, new ItemBuilder(Material.LIME_CONCRETE)
                .name("&a&lCreate Order")
                .lore("&7Reserved: &e" + Texts.shortMoney(safeAmount * safePrice, plugin.currencySymbol()))
                .build(), event -> OrderItemSelectGui.create(plugin, (Player) event.getWhoClicked(), material, safeAmount, safePrice));
    }

    private void reopen(ICEconomyPlugin plugin, Player player, Material material, int amount, double priceEach) {
        new OrderCreateGui(plugin, material, Math.max(1, amount), Math.max(1, priceEach)).open(player);
    }

    private void openSearch(ICEconomyPlugin plugin, Player player, Material selected, int amount, double priceEach) {
        boolean opened = SeleneItemSearchBridge.open(player, selected == null ? "" : selected.name(), material ->
                new OrderCreateGui(plugin, material, amount, priceEach).open(player));
        if (!opened) {
            new OrderMaterialPickerGui(plugin, selected, amount, priceEach, "", 0).open(player);
        }
    }

    private void openPriceSign(ICEconomyPlugin plugin, Player player, Material material, int amount, double currentPrice) {
        plugin.signInputService().open(player, "Order Price", Texts.shortMoney(currentPrice, plugin.currencySymbol()), input -> {
            Double parsed = Texts.parseMoney(input);
            if (parsed == null || parsed <= 0) {
                player.sendMessage(Texts.color("&cPlease enter a valid price. Example: 300M"));
                new OrderCreateGui(plugin, material, amount, currentPrice).open(player);
                return;
            }
            new OrderCreateGui(plugin, material, amount, parsed).open(player);
        });
    }

    private static Material initialMaterial(Player player) {
        Material hand = player.getInventory().getItemInMainHand().getType();
        return hand == Material.AIR || !hand.isItem() ? Material.DIAMOND : hand;
    }

    private static double initialPrice(ICEconomyPlugin plugin, Material material) {
        return Math.max(1, plugin.priceService().getSellWorth(material));
    }
}
