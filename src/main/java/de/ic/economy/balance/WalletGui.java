package de.ic.economy.balance;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.gui.Gui;
import de.ic.economy.sell.SellGui;
import de.ic.economy.shop.ShopGui;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class WalletGui extends Gui {
    public WalletGui(ICEconomyPlugin plugin, Player player) {
        super(Texts.color(plugin.guiPrefix() + "&e&lWallet"), 3);
        fillBorder();
        double balance = plugin.balanceService().get(player.getUniqueId());
        set(13, new ItemBuilder(Material.GOLD_INGOT)
                .name("&e&l" + player.getName())
                .lore("&7Balance: &a" + Texts.money(balance, plugin.currencySymbol()),
                        "&7Short: &f" + Texts.shortMoney(balance, plugin.currencySymbol()),
                        "",
                        "&8Placeholder: %iceconomy_balance_short%")
                .build());
        button(10, new ItemBuilder(Material.CHEST).name("&6&lShop").lore("&7Open the server shop").build(),
                event -> new ShopGui(plugin).open((Player) event.getWhoClicked()));
        button(16, new ItemBuilder(Material.EMERALD).name("&a&lSell").lore("&7Open the worth GUI").build(),
                event -> new SellGui(plugin, (Player) event.getWhoClicked()).open((Player) event.getWhoClicked()));
        button(22, new ItemBuilder(Material.PLAYER_HEAD).name("&b&lBalTop").lore("&7View the richest players").build(),
                event -> new BalTopGui(plugin, 0).open((Player) event.getWhoClicked()));
    }
}
