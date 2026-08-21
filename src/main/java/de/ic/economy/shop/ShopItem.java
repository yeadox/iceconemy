package de.ic.economy.shop;

import org.bukkit.Material;

public record ShopItem(Material material, int amount, double buyPrice) {
}
