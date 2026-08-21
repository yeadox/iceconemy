package de.ic.economy.shop;

import java.util.List;
import org.bukkit.Material;

public record ShopCategory(String key, String title, Material icon, List<ShopItem> items) {
}
