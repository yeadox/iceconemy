package de.ic.economy.shop;

import de.ic.economy.util.Texts;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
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
        FileConfiguration config = YamlConfiguration.loadConfiguration(new java.io.File(plugin.getDataFolder(), "shop.yml"));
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

    public int scalePrices(double multiplier) {
        if (multiplier <= 0 || !Double.isFinite(multiplier)) {
            return 0;
        }
        java.io.File file = new java.io.File(plugin.getDataFolder(), "shop.yml");
        java.io.File backup = new java.io.File(plugin.getDataFolder(), "shop.yml.backup-before-scale");
        try {
            java.nio.file.Files.copy(file.toPath(), backup.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not backup shop.yml", exception);
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = config.getConfigurationSection("categories");
        if (root == null) {
            return 0;
        }
        int changed = 0;
        for (String categoryKey : root.getKeys(false)) {
            ConfigurationSection items = root.getConfigurationSection(categoryKey + ".items");
            if (items == null) {
                continue;
            }
            for (String materialKey : items.getKeys(false)) {
                String path = categoryKey + ".items." + materialKey + ".buy";
                double current = root.getDouble(path, 0);
                root.set(path, Math.max(0, Math.round(current * multiplier)));
                changed++;
            }
        }
        if (changed > 0) {
            try {
                config.save(file);
            } catch (java.io.IOException exception) {
                throw new IllegalStateException("Could not save shop.yml", exception);
            }
            reload();
        }
        return changed;
    }

    public int setBasePrices(double multiplier) {
        if (multiplier <= 0 || !Double.isFinite(multiplier)) {
            return 0;
        }
        java.io.File file = new java.io.File(plugin.getDataFolder(), "shop.yml");
        java.io.File backup = new java.io.File(plugin.getDataFolder(), "shop.yml.backup-before-scalebase");
        try {
            java.nio.file.Files.copy(file.toPath(), backup.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not backup shop.yml", exception);
        }

        FileConfiguration config = loadDefaultShopConfig();
        ConfigurationSection root = config.getConfigurationSection("categories");
        if (root == null) {
            return 0;
        }
        int changed = 0;
        for (String categoryKey : root.getKeys(false)) {
            ConfigurationSection items = root.getConfigurationSection(categoryKey + ".items");
            if (items == null) {
                continue;
            }
            for (String materialKey : items.getKeys(false)) {
                String path = categoryKey + ".items." + materialKey + ".buy";
                double current = root.getDouble(path, 0);
                root.set(path, Math.max(0, Math.round(current * multiplier)));
                changed++;
            }
        }
        try {
            config.save(file);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not save shop.yml", exception);
        }
        reload();
        return changed;
    }

    private FileConfiguration loadDefaultShopConfig() {
        InputStream stream = plugin.getResource("shop-default.yml");
        if (stream == null) {
            stream = plugin.getResource("shop.yml");
        }
        if (stream == null) {
            throw new IllegalStateException("Missing bundled shop defaults");
        }
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not read bundled shop defaults", exception);
        }
    }
}
