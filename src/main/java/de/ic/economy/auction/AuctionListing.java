package de.ic.economy.auction;

import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public record AuctionListing(String id, UUID sellerUuid, String sellerName, ItemStack item, double price,
                             long createdAt, long expiresAt) {
}
