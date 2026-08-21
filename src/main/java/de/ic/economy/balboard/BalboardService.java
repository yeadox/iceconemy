package de.ic.economy.balboard;

import de.ic.economy.economy.BalanceService;
import de.ic.economy.storage.YamlFile;
import de.ic.economy.util.Texts;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class BalboardService {
    private static final String TAG = "iceconomy_balboard";
    private static final String ID_TAG_PREFIX = "iceconomy_balboard_";
    private static final double ACTIVE_RANGE_SQUARED = 24.0 * 24.0;
    private static final double REMOVE_RANGE_SQUARED = 64.0 * 64.0;

    private final JavaPlugin plugin;
    private final BalanceService balances;
    private final YamlFile file;
    private final Map<String, TextDisplay> displays = new ConcurrentHashMap<>();
    private BukkitTask task;
    private long lastBalanceRevision = -1;
    private String cachedText = "";

    public BalboardService(JavaPlugin plugin, BalanceService balances) {
        this.plugin = plugin;
        this.balances = balances;
        this.file = new YamlFile(plugin, "balboards.yml");
    }

    public void start() {
        cleanupLoadedBalboards();
        spawnSaved();
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::updateAll, 40L, 100L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
        }
        for (TextDisplay display : displays.values()) {
            if (display != null && !display.isDead()) {
                display.remove();
            }
        }
        displays.clear();
    }

    public void place(Location location) {
        String id = UUID.randomUUID().toString();
        String path = "boards." + id;
        file.config().set(path + ".world", location.getWorld().getName());
        file.config().set(path + ".x", location.getX());
        file.config().set(path + ".y", location.getY());
        file.config().set(path + ".z", location.getZ());
        file.config().set(path + ".yaw", location.getYaw());
        file.config().set(path + ".pitch", location.getPitch());
        file.save();
        removeTaggedNearby(location, id);
        displays.put(id, spawn(id, location));
        updateAll();
    }

    public boolean removeNearest(Location origin) {
        var section = file.config().getConfigurationSection("boards");
        int removedVisuals = removeBalboardVisualsNear(origin);
        if (section == null) {
            return removedVisuals > 0;
        }
        String nearestId = null;
        double nearestDistance = Double.MAX_VALUE;
        for (String id : section.getKeys(false)) {
            Location location = location(id);
            if (location == null || location.getWorld() == null || !location.getWorld().equals(origin.getWorld())) {
                continue;
            }
            double distance = location.distanceSquared(origin);
            if (distance < nearestDistance) {
                nearestId = id;
                nearestDistance = distance;
            }
        }
        if (nearestId == null || nearestDistance > REMOVE_RANGE_SQUARED) {
            return removedVisuals > 0;
        }
        Location location = location(nearestId);
        TextDisplay display = displays.remove(nearestId);
        if (display != null && !display.isDead()) {
            display.remove();
        }
        if (location != null) {
            removeTaggedNearby(location, nearestId);
        }
        file.config().set("boards." + nearestId, null);
        file.save();
        return true;
    }

    private void spawnSaved() {
        displays.clear();
        var section = file.config().getConfigurationSection("boards");
        if (section == null) {
            return;
        }
        for (String id : section.getKeys(false)) {
            Location location = location(id);
            if (location != null && hasViewerNearby(location)) {
                displays.put(id, spawn(id, location));
            }
        }
        updateAll();
    }

    private TextDisplay spawn(String id, Location location) {
        return location.getWorld().spawn(location, TextDisplay.class, display -> {
            display.setPersistent(false);
            display.setGravity(false);
            display.setBillboard(Display.Billboard.CENTER);
            display.setSeeThrough(false);
            display.setDefaultBackground(false);
            display.setBackgroundColor(org.bukkit.Color.fromARGB(0, 0, 0, 0));
            display.setTextOpacity((byte) 255);
            display.setViewRange(16.0F);
            display.setShadowed(false);
            display.setShadowRadius(0.0F);
            display.setShadowStrength(0.0F);
            display.setInterpolationDuration(0);
            display.setTeleportDuration(0);
            display.setCustomName("ICEconomy Balboard");
            display.setCustomNameVisible(false);
            display.addScoreboardTag(TAG);
            display.addScoreboardTag(ID_TAG_PREFIX + id);
        });
    }

    private void updateAll() {
        String text = boardText();
        var section = file.config().getConfigurationSection("boards");
        if (section == null) {
            return;
        }
        for (String id : section.getKeys(false)) {
            Location location = location(id);
            if (location == null) {
                displays.remove(id);
                continue;
            }
            if (!hasViewerNearby(location)) {
                TextDisplay old = displays.remove(id);
                if (old != null && !old.isDead()) {
                    old.remove();
                }
                continue;
            }
            TextDisplay display = displays.get(id);
            if (display == null || display.isDead() || !display.isValid()) {
                removeTaggedNearby(location, id);
                display = spawn(id, location);
                displays.put(id, display);
            }
            if (!text.equals(display.getText())) {
                display.setText(text);
            }
        }
    }

    private void cleanupLoadedBalboards() {
        for (World world : Bukkit.getWorlds()) {
            for (TextDisplay display : world.getEntitiesByClass(TextDisplay.class)) {
                if (isBalboard(display)) {
                    display.remove();
                }
            }
        }
    }

    private void removeTaggedNearby(Location location, String id) {
        String idTag = ID_TAG_PREFIX + id;
        for (Entity entity : location.getWorld().getNearbyEntities(location, 4, 4, 4)) {
            if (entity instanceof TextDisplay
                    && isBalboard((TextDisplay) entity)
                    && entity.getScoreboardTags().contains(idTag)) {
                entity.remove();
            }
        }
    }

    private int removeBalboardVisualsNear(Location origin) {
        int removed = 0;
        for (Entity entity : origin.getWorld().getNearbyEntities(origin, 64, 64, 64)) {
            if (!(entity instanceof TextDisplay display) || !isBalboard(display)) {
                continue;
            }
            if (entity.getLocation().distanceSquared(origin) > REMOVE_RANGE_SQUARED) {
                continue;
            }
            entity.remove();
            removed++;
        }
        displays.values().removeIf(display -> display == null || display.isDead() || !display.isValid());
        return removed;
    }

    private boolean isBalboard(TextDisplay display) {
        if (display.getScoreboardTags().contains(TAG)) {
            return true;
        }
        String customName = display.getCustomName();
        if (customName != null && Texts.stripColor(customName).equalsIgnoreCase("ICEconomy Balboard")) {
            return true;
        }
        String text = display.getText();
        return text != null && Texts.stripColor(text).contains("BalTop");
    }

    private Location location(String id) {
        String path = "boards." + id;
        World world = Bukkit.getWorld(file.config().getString(path + ".world", ""));
        if (world == null) {
            return null;
        }
        return new Location(world,
                file.config().getDouble(path + ".x"),
                file.config().getDouble(path + ".y"),
                file.config().getDouble(path + ".z"),
                (float) file.config().getDouble(path + ".yaw"),
                (float) file.config().getDouble(path + ".pitch"));
    }

    private boolean hasViewerNearby(Location location) {
        for (org.bukkit.entity.Player player : location.getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(location) <= ACTIVE_RANGE_SQUARED) {
                return true;
            }
        }
        return false;
    }

    private String boardText() {
        long revision = balances.revision();
        if (revision == lastBalanceRevision && !cachedText.isEmpty()) {
            return cachedText;
        }
        StringBuilder builder = new StringBuilder(Texts.color("&6&lBalTop"));
        List<BalanceService.Account> top = balances.top(10);
        for (int i = 0; i < top.size(); i++) {
            BalanceService.Account account = top.get(i);
            builder.append('\n')
                    .append(Texts.color("&e#")).append(i + 1)
                    .append(' ')
                    .append(Texts.color("&f")).append(account.name())
                    .append(' ')
                    .append(Texts.color("&a")).append(Texts.shortNumber(account.balance()));
        }
        cachedText = builder.toString();
        lastBalanceRevision = revision;
        return cachedText;
    }
}
