package de.ic.economy.orders;

import de.ic.economy.util.Texts;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class OrderDeliveryListener implements Listener {
    private final OrderDeliveryService deliveries;

    public OrderDeliveryListener(OrderDeliveryService deliveries) {
        this.deliveries = deliveries;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        int delivered = deliveries.deliver(event.getPlayer());
        if (delivered > 0) {
            event.getPlayer().sendMessage(Texts.color("&aOrder deliveries collected: &f" + delivered + " items"));
        }
    }
}
