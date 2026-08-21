package de.ic.economy.storage;

import java.io.File;
import java.io.IOException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class YamlFile {
    private final File file;
    private FileConfiguration config;

    public YamlFile(JavaPlugin plugin, String name) {
        this.file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            try {
                File parent = file.getParentFile();
                if (parent != null) {
                    parent.mkdirs();
                }
                file.createNewFile();
            } catch (IOException exception) {
                throw new IllegalStateException("Could not create " + name, exception);
            }
        }
        reload();
    }

    public FileConfiguration config() {
        return config;
    }

    public void reload() {
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        try {
            config.save(file);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save " + file.getName(), exception);
        }
    }
}
