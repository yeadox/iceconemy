package de.ic.economy.shop;

import de.ic.economy.util.Texts;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ShopService {
    private final JavaPlugin plugin;
    private final Map<String, ShopCategory> categories = new LinkedHashMap<>();

    public ShopService(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.saveResource("shop.yml", false);
        reload();
    }

    public void reload() {
        categories.clear();
        FileConfiguration config = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(
                new java.io.File(plugin.getDataFolder(), "shop.yml"));
        ConfigurationSection root = config.getConfigurationSection("categories");
        if (root == null) {
            return;
        }
        for (String key : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            Material icon = Material.matchMaterial(section.getString("icon", "CHEST"));
            if (icon == null) {
                icon = Material.CHEST;
            }
            List<ShopItem> items = new ArrayList<>();
            ConfigurationSection itemSection = section.getConfigurationSection("items");
            if (itemSection != null) {
                for (String materialName : itemSection.getKeys(false)) {
                    Material material = Material.matchMaterial(materialName);
                    if (material == null || !material.isItem()) {
                        plugin.getLogger().warning("Invalid shop material: " + materialName);
                        continue;
                    }
                    int amount = Math.max(1, itemSection.getInt(materialName + ".amount", 1));
                    double buy = Math.max(0, itemSection.getDouble(materialName + ".buy", 0));
                    items.add(new ShopItem(material, amount, buy));
                }
            }
            categories.put(key.toLowerCase(java.util.Locale.ROOT),
                    new ShopCategory(key, Texts.color(section.getString("title", key)), icon, items));
        }
    }

    public Collection<ShopCategory> categories() {
        return categories.values();
    }

    public Collection<ShopItem> allItems() {
        List<ShopItem> items = new ArrayList<>();
        for (ShopCategory category : categories.values()) {
            items.addAll(category.items());
        }
        return items;
    }
}
