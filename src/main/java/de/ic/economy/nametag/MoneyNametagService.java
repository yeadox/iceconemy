package de.ic.economy.nametag;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.storage.YamlFile;
import de.ic.economy.util.Texts;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

public class MoneyNametagService {
    private static final String OBJECTIVE = "ic_money_tag";
    private static final TextColor MONEY_GREEN = TextColor.color(0x27F52E);

    private final ICEconomyPlugin plugin;
    private final YamlFile file;
    private final Map<UUID, String> previousBelowName = new HashMap<>();
    private final Map<UUID, Boolean> privateScoreboards = new HashMap<>();

    public MoneyNametagService(ICEconomyPlugin plugin) {
        this.plugin = plugin;
        this.file = new YamlFile(plugin, "money-nametags.yml");
    }

    public void start(JavaPlugin owner) {
        Bukkit.getScheduler().runTaskTimer(owner, this::refreshAllEnabled, 20L, 60L);
    }

    public boolean isEnabled(UUID uuid) {
        return file.config().getBoolean("players." + uuid + ".enabled", false);
    }

    public boolean toggle(Player player) {
        boolean enabled = !isEnabled(player.getUniqueId());
        file.config().set("players." + player.getUniqueId() + ".enabled", enabled);
        file.save();
        if (enabled) {
            apply(player);
        } else {
            remove(player);
        }
        sendActionbar(player, enabled);
        return enabled;
    }

    public void applyIfEnabled(Player player) {
        if (isEnabled(player.getUniqueId())) {
            apply(player);
        }
    }

    public void refreshAllEnabled() {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (isEnabled(viewer.getUniqueId())) {
                apply(viewer);
            }
        }
    }

    public void remove(Player viewer) {
        Scoreboard scoreboard = viewer.getScoreboard();
        Objective objective = scoreboard.getObjective(OBJECTIVE);
        if (objective != null) {
            objective.unregister();
        }
        String previous = previousBelowName.remove(viewer.getUniqueId());
        if (previous != null) {
            Objective previousObjective = scoreboard.getObjective(previous);
            if (previousObjective != null) {
                previousObjective.setDisplaySlot(DisplaySlot.BELOW_NAME);
            }
        }
        if (Boolean.TRUE.equals(privateScoreboards.remove(viewer.getUniqueId()))) {
            viewer.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }

    private void apply(Player viewer) {
        Scoreboard scoreboard = viewer.getScoreboard();
        if (scoreboard == Bukkit.getScoreboardManager().getMainScoreboard()) {
            scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
            viewer.setScoreboard(scoreboard);
            privateScoreboards.put(viewer.getUniqueId(), true);
        }
        Objective below = scoreboard.getObjective(DisplaySlot.BELOW_NAME);
        if (below != null && !OBJECTIVE.equals(below.getName())) {
            previousBelowName.putIfAbsent(viewer.getUniqueId(), below.getName());
        }
        Objective objective = scoreboard.getObjective(OBJECTIVE);
        if (objective == null) {
            objective = scoreboard.registerNewObjective(OBJECTIVE, Criteria.DUMMY, Component.empty());
        }
        objective.displayName(Component.empty());
        objective.setDisplaySlot(DisplaySlot.BELOW_NAME);
        for (Player target : Bukkit.getOnlinePlayers()) {
            Score score = objective.getScore(target.getName());
            score.setScore(0);
            score.numberFormat(NumberFormat.fixed(format(target)));
        }
    }

    private Component format(Player target) {
        double balance = plugin.balanceService().get(target.getUniqueId());
        return Component.text(plugin.currencySymbol(), MONEY_GREEN)
                .append(Component.text(Texts.shortNumber(balance), TextColor.color(0xFFFFFF)));
    }

    private void sendActionbar(Player player, boolean enabled) {
        String state = enabled ? "on" : "off";
        Component message = Component.text("You have money under nametags " + state,
                enabled ? TextColor.color(0x27F52E) : TextColor.color(0xFF5555));
        for (int i = 0; i < 3; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> player.sendActionBar(message), i * 20L);
        }
        player.sendMessage(ChatColor.GRAY + "Money nametags: " + (enabled ? ChatColor.GREEN + "on" : ChatColor.RED + "off"));
    }
}
