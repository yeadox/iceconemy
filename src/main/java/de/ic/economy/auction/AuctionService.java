package de.ic.economy.auction;

import de.ic.economy.storage.YamlFile;
import de.ic.economy.util.ItemSerialization;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class AuctionService {
    private final JavaPlugin plugin;
    private final YamlFile file;
    private final List<AuctionListing> listings = new ArrayList<>();

    public AuctionService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new YamlFile(plugin, "auctions.yml");
        load();
    }

    public List<AuctionListing> activeListings() {
        return new ArrayList<>(listings);
    }

    public long durationMillis() {
        return plugin.getConfig().getLong("auction.listing-duration-hours", 48) * 60L * 60L * 1000L;
    }

    public double feePercent() {
        return plugin.getConfig().getDouble("auction.fee-percent", 2.5);
    }

    public AuctionListing add(UUID sellerUuid, String sellerName, ItemStack item, double price) {
        AuctionListing listing = new AuctionListing(UUID.randomUUID().toString().substring(0, 8), sellerUuid, sellerName,
                item.clone(), price, System.currentTimeMillis(), System.currentTimeMillis() + durationMillis());
        listings.add(listing);
        save();
        return listing;
    }

    public Optional<AuctionListing> find(String id) {
        return listings.stream().filter(listing -> listing.id().equalsIgnoreCase(id)).findFirst();
    }

    public boolean remove(String id) {
        boolean removed = listings.removeIf(listing -> listing.id().equalsIgnoreCase(id));
        if (removed) {
            save();
        }
        return removed;
    }

    public List<AuctionListing> own(UUID uuid) {
        return listings.stream().filter(listing -> listing.sellerUuid().equals(uuid)).toList();
    }

    private void load() {
        listings.clear();
        ConfigurationSection root = file.config().getConfigurationSection("listings");
        if (root == null) {
            return;
        }
        for (String id : root.getKeys(false)) {
            try {
                UUID seller = UUID.fromString(root.getString(id + ".sellerUuid"));
                String sellerName = root.getString(id + ".sellerName", "Unknown");
                ItemStack item = ItemSerialization.decode(root.getString(id + ".item"));
                double price = root.getDouble(id + ".price");
                long createdAt = root.getLong(id + ".createdAt");
                long expiresAt = root.getLong(id + ".expiresAt");
                listings.add(new AuctionListing(id, seller, sellerName, item, price, createdAt, expiresAt));
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Skipped broken auction listing " + id);
            }
        }
    }

    public void save() {
        file.config().set("listings", null);
        for (AuctionListing listing : listings) {
            String path = "listings." + listing.id();
            file.config().set(path + ".sellerUuid", listing.sellerUuid().toString());
            file.config().set(path + ".sellerName", listing.sellerName());
            file.config().set(path + ".item", ItemSerialization.encode(listing.item()));
            file.config().set(path + ".price", listing.price());
            file.config().set(path + ".createdAt", listing.createdAt());
            file.config().set(path + ".expiresAt", listing.expiresAt());
        }
        file.save();
    }
}
