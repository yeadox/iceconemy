package de.ic.economy.economy;

import de.ic.economy.shop.ShopItem;
import de.ic.economy.storage.YamlFile;
import java.util.Collection;
import java.util.Locale;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

public class PriceService {
    private final JavaPlugin plugin;
    private final YamlFile file;

    public PriceService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new YamlFile(plugin, "worths.yml");
        seedDefaults();
    }

    public double getSellWorth(Material material) {
        if (material == null || material == Material.AIR || !material.isItem()) {
            return 0;
        }
        String key = material.name();
        if (!file.config().contains("items." + key)) {
            double worth = defaultWorth(material);
            file.config().set("items." + key, worth);
            file.save();
            return worth;
        }
        return Math.max(0, file.config().getDouble("items." + key));
    }

    public void setSellWorth(Material material, double worth) {
        file.config().set("items." + material.name(), Math.max(0, worth));
        file.save();
    }

    public int scalePrices(double multiplier) {
        if (multiplier <= 0 || !Double.isFinite(multiplier)) {
            return 0;
        }
        file.backup(".backup-before-scale");
        ConfigurationSection items = file.config().getConfigurationSection("items");
        if (items == null) {
            return 0;
        }
        int changed = 0;
        for (String key : items.getKeys(false)) {
            double current = items.getDouble(key, 0);
            file.config().set("items." + key, Math.max(0, Math.round(current * multiplier)));
            changed++;
        }
        if (changed > 0) {
            file.save();
        }
        return changed;
    }

    public int setBasePrices(double multiplier, Collection<ShopItem> shopItems) {
        if (multiplier <= 0 || !Double.isFinite(multiplier)) {
            return 0;
        }
        file.backup(".backup-before-scalebase");
        if (file.config().getConfigurationSection("items") == null) {
            file.config().createSection("items");
        }
        int changed = 0;
        for (Material material : Material.values()) {
            if (material.isItem() && material != Material.AIR) {
                file.config().set("items." + material.name(), scaledBaseWorth(material, multiplier));
                changed++;
            }
        }
        for (ShopItem item : shopItems) {
            file.config().set("items." + item.material().name(), Math.max(0, Math.round(item.buyPrice() * 0.25)));
        }
        file.save();
        return changed;
    }

    public void ensureShopWorths(Collection<ShopItem> shopItems) {
        boolean changed = false;
        for (ShopItem item : shopItems) {
            String path = "items." + item.material().name();
            if (!file.config().contains(path) || file.config().getDouble(path) == defaultWorth(item.material())) {
                file.config().set(path, Math.round(item.buyPrice() * 0.25));
                changed = true;
            }
        }
        if (changed) {
            file.save();
        }
    }

    private void seedDefaults() {
        boolean changed = false;
        ConfigurationSection items = file.config().getConfigurationSection("items");
        if (items == null) {
            file.config().createSection("items");
            changed = true;
        }
        changed |= seed(Material.ELYTRA, defaultWorth(Material.ELYTRA));
        changed |= seed(Material.NETHERITE_INGOT, defaultWorth(Material.NETHERITE_INGOT));
        changed |= seed(Material.NETHERITE_BLOCK, defaultWorth(Material.NETHERITE_BLOCK));
        changed |= seed(Material.NETHERITE_SCRAP, defaultWorth(Material.NETHERITE_SCRAP));
        changed |= seed(Material.ANCIENT_DEBRIS, defaultWorth(Material.ANCIENT_DEBRIS));
        changed |= seed(Material.ENCHANTED_GOLDEN_APPLE, defaultWorth(Material.ENCHANTED_GOLDEN_APPLE));
        changed |= seed(Material.TOTEM_OF_UNDYING, defaultWorth(Material.TOTEM_OF_UNDYING));
        for (Material material : Material.values()) {
            if (material.isItem() && material != Material.AIR) {
                changed |= seed(material, defaultWorth(material));
            }
        }
        if (changed) {
            file.save();
        }
    }

    private boolean seed(Material material, double worth) {
        String path = "items." + material.name();
        if (file.config().contains(path)) {
            return false;
        }
        file.config().set(path, worth);
        return true;
    }

    private double defaultWorth(Material material) {
        return scaledBaseWorth(material, configuredBaseScale());
    }

    private double scaledBaseWorth(Material material, double multiplier) {
        return Math.round(baseDefaultWorth(material) * multiplier);
    }

    private double configuredBaseScale() {
        String base = plugin.getConfig().getString("economy.base", "default").toLowerCase(Locale.ROOT);
        if (base.equals("inflation")) {
            return Math.max(1, plugin.getConfig().getDouble("economy.inflation-multiplier", 100));
        }
        if (base.equals("custom")) {
            return Math.max(0.01, plugin.getConfig().getDouble("economy.custom-scale", 1));
        }
        return 1;
    }

    private double baseDefaultWorth(Material material) {
        String name = material.name().toLowerCase(Locale.ROOT);
        if (material == Material.ELYTRA) {
            return 30_000;
        }
        if (material == Material.NETHERITE_INGOT) {
            return 100_000;
        }
        if (material == Material.NETHERITE_BLOCK) {
            return 900_000;
        }
        if (material == Material.NETHERITE_SCRAP) {
            return 25_000;
        }
        if (material == Material.ANCIENT_DEBRIS) {
            return 30_000;
        }
        if (material == Material.ENCHANTED_GOLDEN_APPLE) {
            return 2_000;
        }
        if (name.contains("netherite")) {
            if (name.contains("sword") || name.contains("chestplate") || name.contains("leggings")) {
                return 2_000;
            }
            if (name.contains("helmet") || name.contains("boots") || name.contains("pickaxe")
                    || name.contains("axe") || name.contains("shovel") || name.contains("hoe")) {
                return 1_500;
            }
            return 1_000;
        }
        if (name.contains("diamond")) {
            if (name.contains("block")) {
                return 2_000;
            }
            if (name.contains("ore")) {
                return 300;
            }
            if (name.contains("sword") || name.contains("chestplate") || name.contains("leggings")) {
                return 900;
            }
            if (name.contains("helmet") || name.contains("boots") || name.contains("pickaxe")
                    || name.contains("axe") || name.contains("shovel") || name.contains("hoe")) {
                return 650;
            }
            return 250;
        }
        if (name.contains("emerald")) {
            return name.contains("block") ? 900 : name.contains("ore") ? 150 : 100;
        }
        if (name.contains("gold")) {
            if (name.contains("block")) {
                return 450;
            }
            if (name.contains("ore")) {
                return 75;
            }
            if (name.contains("apple")) {
                return 63;
            }
            return 50;
        }
        if (name.contains("iron")) {
            if (name.contains("block")) {
                return 180;
            }
            if (name.contains("golem_spawn_egg")) {
                return 2_000;
            }
            return name.contains("ore") ? 35 : 20;
        }
        if (name.contains("copper")) {
            return name.contains("block") ? 45 : name.contains("ore") ? 12 : 5;
        }
        if (name.contains("coal")) {
            return name.contains("block") ? 45 : name.contains("ore") ? 12 : 5;
        }
        if (name.contains("lapis")) {
            return name.contains("block") ? 90 : name.contains("ore") ? 25 : 10;
        }
        if (name.contains("redstone")) {
            return name.contains("block") ? 90 : name.contains("ore") ? 25 : 10;
        }
        if (name.contains("shulker")) {
            return name.contains("box") ? 200 : 88;
        }
        if (name.contains("spawn_egg")) {
            return 2_000;
        }
        if (name.contains("smithing_template")) {
            return 1_500;
        }
        if (name.contains("music_disc")) {
            return 1_250;
        }
        if (name.contains("banner_pattern")) {
            return 750;
        }
        if (name.contains("armor_trim")) {
            return 1_500;
        }
        if (name.contains("sherd")) {
            return 300;
        }
        if (name.contains("head") || name.contains("skull")) {
            return name.contains("dragon") ? 2_000 : 500;
        }
        if (name.contains("beacon") || name.contains("conduit") || name.contains("heart_of_the_sea")) {
            return 2_000;
        }
        if (name.contains("dragon") || name.contains("nether_star")) {
            return 2_000;
        }
        if (name.contains("trident")) {
            return 1_500;
        }
        if (name.contains("totem")) {
            return 375;
        }
        if (name.contains("end_crystal")) {
            return 88;
        }
        if (name.contains("ender_pearl")) {
            return 19;
        }
        if (name.contains("blaze_rod")) {
            return 38;
        }
        if (name.contains("ghast_tear")) {
            return 88;
        }
        if (name.contains("magma_cream") || name.contains("nether_wart")) {
            return 24;
        }
        if (name.contains("quartz")) {
            return name.contains("block") ? 30 : 8;
        }
        if (name.contains("obsidian")) {
            return name.contains("crying") ? 38 : 25;
        }
        if (name.contains("slime_ball")) {
            return 25;
        }
        if (name.contains("phantom_membrane")) {
            return 100;
        }
        if (name.contains("breeze_rod") || name.contains("heavy_core")) {
            return 1_500;
        }
        if (name.contains("trial_key") || name.contains("ominous")) {
            return 1_000;
        }
        if (name.contains("saddle") || name.contains("name_tag")) {
            return 250;
        }
        if (name.contains("experience_bottle")) {
            return 25;
        }
        if (name.contains("potion") || name.contains("tipped_arrow")) {
            return 50;
        }
        if (name.contains("enchanted_book")) {
            return 300;
        }
        if (name.contains("book")) {
            return 20;
        }
        if (name.contains("wool") || name.contains("carpet")) {
            return 10;
        }
        if (name.contains("concrete") || name.contains("terracotta") || name.contains("glazed_terracotta")) {
            return 12;
        }
        if (name.contains("glass")) {
            return 10;
        }
        if (name.contains("log") || name.contains("stem") || name.contains("hyphae")) {
            return 10;
        }
        if (name.contains("planks") || name.contains("slab") || name.contains("stairs")
                || name.contains("fence") || name.contains("door") || name.contains("trapdoor")) {
            return 8;
        }
        if (name.contains("stone") || name.contains("deepslate") || name.contains("granite")
                || name.contains("diorite") || name.contains("andesite") || name.contains("tuff")
                || name.contains("basalt") || name.contains("blackstone")) {
            return 10;
        }
        if (name.contains("sand") || name.contains("gravel") || name.contains("dirt")
                || name.contains("mud") || name.contains("clay")) {
            return 10;
        }
        if (name.contains("ore")) {
            return 75;
        }
        if (name.contains("bucket")) {
            return name.contains("lava") ? 80 : 50;
        }
        if (name.contains("minecart") || name.contains("rail")) {
            return 35;
        }
        if (name.contains("hopper")) {
            return 150;
        }
        if (name.contains("anvil")) {
            return 200;
        }
        if (name.contains("brewing_stand")) {
            return 75;
        }
        if (name.contains("enchanting_table")) {
            return 500;
        }
        if (name.contains("sword") || name.contains("helmet") || name.contains("chestplate")
                || name.contains("leggings") || name.contains("boots") || name.contains("pickaxe")
                || name.contains("axe") || name.contains("shovel") || name.contains("hoe")) {
            return 150;
        }
        if (name.contains("bow") || name.contains("crossbow") || name.contains("shield")) {
            return 100;
        }
        if (name.contains("fish") || name.contains("beef") || name.contains("porkchop")
                || name.contains("chicken") || name.contains("mutton") || name.contains("rabbit")) {
            return 15;
        }
        if (name.contains("apple") || name.contains("bread") || name.contains("carrot")
                || name.contains("potato") || name.contains("beetroot") || name.contains("melon")
                || name.contains("pumpkin") || name.contains("cookie")) {
            return 10;
        }
        if (name.contains("seed") || name.contains("sapling") || name.contains("flower")
                || name.contains("leaves") || name.contains("kelp") || name.contains("bamboo")
                || name.contains("sugar_cane") || name.contains("cactus")) {
            return 10;
        }
        if (name.contains("redstone") || name.contains("repeater") || name.contains("comparator")
                || name.contains("piston") || name.contains("observer") || name.contains("dispenser")
                || name.contains("dropper")) {
            return 50;
        }
        return 25;
    }
}
