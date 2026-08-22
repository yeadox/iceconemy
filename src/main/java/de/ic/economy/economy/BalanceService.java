package de.ic.economy.economy;

import de.ic.economy.storage.YamlFile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class BalanceService {
    private final YamlFile file;
    private final double startingBalance;
    private long revision;

    public BalanceService(JavaPlugin plugin) {
        this.file = new YamlFile(plugin, "balances.yml");
        this.startingBalance = plugin.getConfig().getDouble("starting-balance", 0.0);
    }

    public void touch(Player player) {
        String path = player.getUniqueId().toString();
        boolean changed = false;
        if (!file.config().contains(path + ".balance")) {
            file.config().set(path + ".balance", startingBalance);
            changed = true;
        }
        if (!player.getName().equals(file.config().getString(path + ".name"))) {
            changed = true;
        }
        file.config().set(path + ".name", player.getName());
        file.save();
        if (changed) {
            revision++;
        }
    }

    public double get(UUID uuid) {
        return file.config().getDouble(uuid.toString() + ".balance", startingBalance);
    }

    public String getName(UUID uuid) {
        String stored = file.config().getString(uuid.toString() + ".name");
        if (stored != null) {
            return stored;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
        return offlinePlayer.getName() == null ? uuid.toString().substring(0, 8) : offlinePlayer.getName();
    }

    public void set(UUID uuid, double amount) {
        double value = Math.max(0, amount);
        if (Double.compare(get(uuid), value) == 0) {
            return;
        }
        file.config().set(uuid.toString() + ".balance", value);
        file.save();
        revision++;
    }

    public void deposit(UUID uuid, double amount) {
        if (amount <= 0) {
            return;
        }
        set(uuid, get(uuid) + amount);
    }

    public boolean withdraw(UUID uuid, double amount) {
        if (amount <= 0) {
            return true;
        }
        double balance = get(uuid);
        if (balance < amount) {
            return false;
        }
        set(uuid, balance - amount);
        return true;
    }

    public int scaleBalances(double multiplier) {
        if (multiplier <= 0 || !Double.isFinite(multiplier)) {
            return 0;
        }
        file.backup(".backup-before-scale");
        ConfigurationSection section = file.config();
        int changed = 0;
        for (String key : section.getKeys(false)) {
            try {
                UUID.fromString(key);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            String path = key + ".balance";
            if (!file.config().contains(path)) {
                continue;
            }
            double current = file.config().getDouble(path, startingBalance);
            file.config().set(path, Math.max(0, Math.round(current * multiplier)));
            changed++;
        }
        if (changed > 0) {
            file.save();
            revision++;
        }
        return changed;
    }

    public Optional<UUID> findPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return Optional.of(online.getUniqueId());
        }
        ConfigurationSection section = file.config();
        for (String key : section.getKeys(false)) {
            if (name.equalsIgnoreCase(section.getString(key + ".name"))) {
                try {
                    return Optional.of(UUID.fromString(key));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return Optional.empty();
    }

    public List<Account> top(int limit) {
        List<Account> accounts = new ArrayList<>();
        ConfigurationSection section = file.config();
        for (String key : section.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                accounts.add(new Account(uuid, getName(uuid), section.getDouble(key + ".balance")));
            } catch (IllegalArgumentException ignored) {
            }
        }
        accounts.sort(Comparator.comparingDouble(Account::balance).reversed());
        return accounts.subList(0, Math.min(limit, accounts.size()));
    }

    public long revision() {
        return revision;
    }

    public record Account(UUID uuid, String name, double balance) {
    }
}
