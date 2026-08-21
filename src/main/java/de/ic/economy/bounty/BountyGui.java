package de.ic.economy.bounty;

import de.ic.economy.ICEconomyPlugin;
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

public class BountyGui extends Gui {
    private static final int[] SLOTS = {
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44
    };

    public BountyGui(ICEconomyPlugin plugin, int page) {
        super(Texts.color(plugin.guiPrefix() + "&c&lBounties"), 6);
        List<BountyEntry> top = plugin.bountyService().top(200);
        int start = page * SLOTS.length;
        for (int i = 0; i < SLOTS.length && start + i < top.size(); i++) {
            BountyEntry entry = top.get(start + i);
            set(SLOTS[i], head(entry, start + i + 1, plugin.currencySymbol()));
        }
        set(49, new ItemBuilder(Material.REDSTONE)
                .name("&c&lBounty")
                .lore("&7Add a bounty:",
                        "&f/bounty add <player> <amount>",
                        "",
                        "&7You may raise your own bounty,",
                        "&7but you cannot claim it.")
                .build());
        if (page > 0) {
            button(45, new ItemBuilder(Material.SPECTRAL_ARROW).name("&ePrevious Page").build(),
                    event -> new BountyGui(plugin, page - 1).open((Player) event.getWhoClicked()));
        }
        if (start + SLOTS.length < top.size()) {
            button(53, new ItemBuilder(Material.SPECTRAL_ARROW).name("&eNext Page").build(),
                    event -> new BountyGui(plugin, page + 1).open((Player) event.getWhoClicked()));
        }
    }

    private ItemStack head(BountyEntry entry, int rank, String symbol) {
        ItemStack stack = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) stack.getItemMeta();
        if (meta != null) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(entry.uuid());
            meta.setOwningPlayer(offlinePlayer);
            meta.setDisplayName(Texts.color("&c#" + rank + " &f" + entry.name()));
            meta.setLore(List.of(
                    Texts.color("&7Bounty: &c" + Texts.shortMoney(entry.bounty(), symbol)),
                    Texts.color("&7Claim: &fKill the player")
            ));
            stack.setItemMeta(meta);
        }
        return stack;
    }
}
