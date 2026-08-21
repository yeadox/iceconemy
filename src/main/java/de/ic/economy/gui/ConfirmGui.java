package de.ic.economy.gui;

import de.ic.economy.util.ItemBuilder;
import de.ic.economy.util.Texts;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ConfirmGui extends Gui {
    public ConfirmGui(String title, Runnable confirm, Runnable cancel) {
        super(Texts.color(title), 3);
        fillBorder();
        button(11, new ItemBuilder(Material.LIME_CONCRETE)
                .name("&a&lConfirm")
                .lore("&7Click to run this action.")
                .build(), event -> {
            ((Player) event.getWhoClicked()).closeInventory();
            confirm.run();
        });
        button(15, new ItemBuilder(Material.RED_CONCRETE)
                .name("&c&lCancel")
                .lore("&7Go back without changes.")
                .build(), event -> {
            ((Player) event.getWhoClicked()).closeInventory();
            cancel.run();
        });
    }
}
