package de.ic.economy.economy;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {
    private final BalanceService balances;

    public PlayerJoinListener(BalanceService balances) {
        this.balances = balances;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        balances.touch(event.getPlayer());
    }
}
