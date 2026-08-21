package de.ic.economy.balance;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.economy.BalanceService;
import de.ic.economy.gui.Gui;
import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

public class BalTopGui extends Gui {
    private static final int[] SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44
    };

    public BalTopGui(ICEconomyPlugin plugin, int page) {
        super(Texts.color(plugin.guiPrefix() + "&b&lBalTop"), 6);
        List<BalanceService.Account> top = plugin.balanceService().top(200);
        int start = page * SLOTS.length;
        for (int i = 0; i < SLOTS.length && start + i < top.size(); i++) {
            int rank = start + i + 1;
            BalanceService.Account account = top.get(start + i);
            set(SLOTS[i], head(account, rank, plugin.currencySymbol()));
        }
        if (page > 0) {
            button(48, new ItemBuilder(Material.SPECTRAL_ARROW).name("&ePrevious Page").build(),
                    event -> new BalTopGui(plugin, page - 1).open((Player) event.getWhoClicked()));
        }
        if (start + SLOTS.length < top.size()) {
            button(53, new ItemBuilder(Material.SPECTRAL_ARROW).name("&eNext Page").build(),
                    event -> new BalTopGui(plugin, page + 1).open((Player) event.getWhoClicked()));
        }
        button(45, new ItemBuilder(Material.ARROW).name("&eBack").build(),
                event -> new WalletGui(plugin, (Player) event.getWhoClicked()).open((Player) event.getWhoClicked()));
    }

    private ItemStack head(BalanceService.Account account, int rank, String symbol) {
        ItemStack stack = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) stack.getItemMeta();
        if (meta != null) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(account.uuid());
            meta.setOwningPlayer(offlinePlayer);
            meta.setDisplayName(Texts.color("&e#" + rank + " &f" + account.name()));
            meta.setLore(List.of(Texts.color("&7Balance: &a" + Texts.money(account.balance(), symbol)),
                    Texts.color("&7Short: &f" + Texts.shortMoney(account.balance(), symbol))));
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
