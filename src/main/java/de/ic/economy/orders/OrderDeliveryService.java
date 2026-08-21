package de.ic.economy.orders;

import de.ic.economy.storage.YamlFile;
import de.ic.economy.util.InventoryUtil;
import de.ic.economy.util.ItemSerialization;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class OrderDeliveryService {
    private final YamlFile file;
    private final JavaPlugin plugin;

    public OrderDeliveryService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new YamlFile(plugin, "order-deliveries.yml");
    }

    public void add(UUID uuid, ItemStack item, int amount) {
        if (amount <= 0) {
            return;
        }
        int maxStack = Math.max(1, item.getMaxStackSize());
        int remaining = amount;
        while (remaining > 0) {
            int stackAmount = Math.min(maxStack, remaining);
            ItemStack copy = item.clone();
            copy.setAmount(stackAmount);
            String key = UUID.randomUUID().toString();
            file.config().set("deliveries." + uuid + "." + key, ItemSerialization.encode(copy));
            remaining -= stackAmount;
        }
        file.save();
    }

    public void notifyAdded(UUID uuid, int amount) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            player.sendMessage(de.ic.economy.util.Texts.color("&aAn order delivery arrived: &f" + amount
                    + " items &7(/orders collect)"));
        }
    }

    public List<DeliveryEntry> entries(UUID uuid) {
        String path = "deliveries." + uuid;
        ConfigurationSection section = file.config().getConfigurationSection(path);
        List<DeliveryEntry> entries = new ArrayList<>();
        if (section == null) {
            return entries;
        }
        for (String key : section.getKeys(false)) {
            try {
                entries.add(new DeliveryEntry(key, ItemSerialization.decode(section.getString(key))));
            } catch (RuntimeException ignored) {
            }
        }
        return entries;
    }

    public void replace(UUID uuid, List<ItemStack> items) {
        String path = "deliveries." + uuid;
        file.config().set(path, null);
        for (ItemStack item : items) {
            if (item == null || item.getType().isAir() || item.getAmount() <= 0) {
                continue;
            }
            file.config().set(path + "." + UUID.randomUUID(), ItemSerialization.encode(item));
        }
        file.save();
    }

    public int pendingItems(UUID uuid) {
        int amount = 0;
        for (DeliveryEntry entry : entries(uuid)) {
            amount += entry.item().getAmount();
        }
        return amount;
    }

    public int deliver(Player player) {
        List<DeliveryEntry> entries = entries(player.getUniqueId());
        if (entries.isEmpty()) {
            return 0;
        }
        List<ItemStack> items = new ArrayList<>();
        for (DeliveryEntry entry : entries) {
            items.add(entry.item());
        }
        file.config().set("deliveries." + player.getUniqueId(), null);
        file.save();

        int delivered = 0;
        for (ItemStack item : items) {
            delivered += item.getAmount();
            InventoryUtil.giveOrDrop(player, item);
        }
        player.updateInventory();
        return delivered;
    }

    public JavaPlugin plugin() {
        return plugin;
    }

    public record DeliveryEntry(String id, ItemStack item) {
    }
}
