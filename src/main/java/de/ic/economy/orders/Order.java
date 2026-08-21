package de.ic.economy.orders;

import java.util.UUID;
import org.bukkit.inventory.ItemStack;

public record Order(String id, UUID buyerUuid, String buyerName, ItemStack item, int totalAmount, int remainingAmount,
                    double priceEach, long createdAt, long expiresAt) {
    public Order withRemaining(int remaining) {
        return new Order(id, buyerUuid, buyerName, item, totalAmount, remaining, priceEach, createdAt, expiresAt);
    }
}
