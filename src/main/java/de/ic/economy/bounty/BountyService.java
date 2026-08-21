package de.ic.economy.bounty;

import de.ic.economy.storage.YamlFile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

public class BountyService {
    private final YamlFile file;

    public BountyService(JavaPlugin plugin) {
        this.file = new YamlFile(plugin, "bounties.yml");
    }

    public double get(UUID uuid) {
        return file.config().getDouble("players." + uuid + ".bounty", 0.0);
    }

    public void add(UUID uuid, String name, double amount) {
        if (amount <= 0) {
            return;
        }
        String path = "players." + uuid;
        file.config().set(path + ".name", name);
        file.config().set(path + ".bounty", get(uuid) + amount);
        file.save();
    }

    public void clear(UUID uuid) {
        file.config().set("players." + uuid + ".bounty", 0.0);
        file.save();
    }

    public List<BountyEntry> top(int limit) {
        List<BountyEntry> entries = new ArrayList<>();
        ConfigurationSection section = file.config().getConfigurationSection("players");
        if (section == null) {
            return entries;
        }
        for (String key : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                double bounty = section.getDouble(key + ".bounty");
                if (bounty <= 0) {
                    continue;
                }
                String name = section.getString(key + ".name", key.substring(0, 8));
                entries.add(new BountyEntry(uuid, name, bounty));
            } catch (IllegalArgumentException ignored) {
            }
        }
        entries.sort(Comparator.comparingDouble(BountyEntry::bounty).reversed());
        return entries.subList(0, Math.min(limit, entries.size()));
    }
}
