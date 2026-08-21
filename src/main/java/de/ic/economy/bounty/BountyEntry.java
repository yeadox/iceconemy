package de.ic.economy.bounty;

import java.util.UUID;

public record BountyEntry(UUID uuid, String name, double bounty) {
}
