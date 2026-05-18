package de.simon.yodakit.data;

import java.util.UUID;

public record PlayerStats(UUID uuid, String lastName, int usageCount, long lastUsed) {
}