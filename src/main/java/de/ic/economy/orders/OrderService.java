package de.ic.economy.orders;

import de.ic.economy.storage.YamlFile;
import de.ic.economy.util.ItemSerialization;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class OrderService {
    private final JavaPlugin plugin;
    private final YamlFile file;
    private final List<Order> orders = new ArrayList<>();

    public OrderService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new YamlFile(plugin, "orders.yml");
        load();
    }

    public long durationMillis() {
        return plugin.getConfig().getLong("orders.duration-hours", 72) * 60L * 60L * 1000L;
    }

    public List<Order> activeOrders() {
        return new ArrayList<>(orders);
    }

    public Order add(UUID buyerUuid, String buyerName, ItemStack item, int amount, double priceEach) {
        ItemStack single = item.clone();
        single.setAmount(1);
        Order order = new Order(UUID.randomUUID().toString().substring(0, 8), buyerUuid, buyerName, single,
                amount, amount, priceEach, System.currentTimeMillis(), System.currentTimeMillis() + durationMillis());
        orders.add(order);
        save();
        return order;
    }

    public Optional<Order> find(String id) {
        return orders.stream().filter(order -> order.id().equalsIgnoreCase(id)).findFirst();
    }

    public void update(Order order) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).id().equalsIgnoreCase(order.id())) {
                if (order.remainingAmount() <= 0) {
                    orders.remove(i);
                } else {
                    orders.set(i, order);
                }
                save();
                return;
            }
        }
    }

    public boolean remove(String id) {
        boolean removed = orders.removeIf(order -> order.id().equalsIgnoreCase(id));
        if (removed) {
            save();
        }
        return removed;
    }

    private void load() {
        orders.clear();
        ConfigurationSection root = file.config().getConfigurationSection("orders");
        if (root == null) {
            return;
        }
        for (String id : root.getKeys(false)) {
            try {
                UUID buyer = UUID.fromString(root.getString(id + ".buyerUuid"));
                String buyerName = root.getString(id + ".buyerName", "Unknown");
                ItemStack item = ItemSerialization.decode(root.getString(id + ".item"));
                int total = root.getInt(id + ".totalAmount");
                int remaining = root.getInt(id + ".remainingAmount");
                double priceEach = root.getDouble(id + ".priceEach");
                long createdAt = root.getLong(id + ".createdAt");
                long expiresAt = root.getLong(id + ".expiresAt");
                orders.add(new Order(id, buyer, buyerName, item, total, remaining, priceEach, createdAt, expiresAt));
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Skipped broken order " + id);
            }
        }
    }

    public void save() {
        file.config().set("orders", null);
        for (Order order : orders) {
            String path = "orders." + order.id();
            file.config().set(path + ".buyerUuid", order.buyerUuid().toString());
            file.config().set(path + ".buyerName", order.buyerName());
            file.config().set(path + ".item", ItemSerialization.encode(order.item()));
            file.config().set(path + ".totalAmount", order.totalAmount());
            file.config().set(path + ".remainingAmount", order.remainingAmount());
            file.config().set(path + ".priceEach", order.priceEach());
            file.config().set(path + ".createdAt", order.createdAt());
            file.config().set(path + ".expiresAt", order.expiresAt());
        }
        file.save();
    }
}
