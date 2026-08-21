package de.ic.economy.input;

import de.ic.economy.util.Texts;
import io.papermc.paper.event.packet.UncheckedSignChangeEvent;
import io.papermc.paper.math.BlockPosition;
import io.papermc.paper.math.Position;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class SignInputService implements Listener {
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final JavaPlugin plugin;
    private final Map<UUID, PendingInput> pendingInputs = new HashMap<>();

    public SignInputService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, String title, String currentValue, Consumer<String> callback) {
        Location location = player.getLocation().getBlock().getLocation().add(0, 2, 0);
        pendingInputs.put(player.getUniqueId(), new PendingInput(location, callback));

        player.closeInventory();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                pendingInputs.remove(player.getUniqueId());
                return;
            }
            String[] lines = {
                    Texts.stripColor(title),
                    "Old: " + Texts.stripColor(currentValue),
                    "",
                    ""
            };
            player.sendBlockChange(location, Material.OAK_SIGN.createBlockData());
            player.sendSignChange(location, lines, DyeColor.BLACK, false);
            player.openVirtualSign(Position.block(location), Side.FRONT);
        }, 1L);
    }

    @EventHandler
    public void onUncheckedSignChange(UncheckedSignChangeEvent event) {
        PendingInput input = pendingInputs.get(event.getPlayer().getUniqueId());
        if (input == null || !sameBlock(input.location(), event.getEditedBlockPosition())) {
            return;
        }
        pendingInputs.remove(event.getPlayer().getUniqueId());
        event.setCancelled(true);
        restoreClientBlock(event.getPlayer(), input.location());

        List<String> lines = event.lines().stream().map(this::plain).toList();
        String value = firstMoneyLikeLine(lines);
        Bukkit.getScheduler().runTask(plugin, () -> input.callback().accept(value));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        pendingInputs.remove(event.getPlayer().getUniqueId());
    }

    private void restoreClientBlock(Player player, Location location) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                player.sendBlockChange(location, location.getBlock().getBlockData());
            }
        }, 1L);
    }

    private boolean sameBlock(Location location, BlockPosition position) {
        return location.getBlockX() == position.blockX()
                && location.getBlockY() == position.blockY()
                && location.getBlockZ() == position.blockZ();
    }

    private String firstMoneyLikeLine(List<String> lines) {
        for (String line : lines) {
            String clean = Texts.stripColor(line).trim();
            if (Texts.parseMoney(clean) != null) {
                return clean;
            }
        }
        return lines.stream()
                .map(line -> Texts.stripColor(line).trim())
                .filter(line -> !line.isEmpty())
                .findFirst()
                .orElse("");
    }

    private String plain(Component component) {
        return PLAIN.serialize(component);
    }

    private record PendingInput(Location location, Consumer<String> callback) {
    }
}
