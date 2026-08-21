package de.ic.economy.nametag;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

public class MoneyNametagListener implements Listener {
    private final MoneyNametagService service;
    private final Plugin plugin;

    public MoneyNametagListener(MoneyNametagService service, Plugin plugin) {
        this.service = service;
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        service.applyIfEnabled(event.getPlayer());
        Bukkit.getScheduler().runTaskLater(plugin, service::refreshAllEnabled, 20L);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Bukkit.getScheduler().runTaskLater(plugin, service::refreshAllEnabled, 1L);
    }
}
