package de.ic.economy.bounty;

import de.ic.economy.ICEconomyPlugin;
import de.ic.economy.util.Texts;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class BountyListener implements Listener {
    private final ICEconomyPlugin plugin;

    public BountyListener(ICEconomyPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.getUniqueId().equals(victim.getUniqueId())) {
            return;
        }
        double bounty = plugin.bountyService().get(victim.getUniqueId());
        if (bounty <= 0) {
            return;
        }
        plugin.bountyService().clear(victim.getUniqueId());
        plugin.balanceService().deposit(killer.getUniqueId(), bounty);
        killer.sendMessage(Texts.color("&cBounty claimed: &e" + Texts.shortMoney(bounty, plugin.currencySymbol())
                + " &7for &f" + victim.getName()));
        victim.sendMessage(Texts.color("&cYour bounty was claimed by &f" + killer.getName() + "&c."));
    }
}
