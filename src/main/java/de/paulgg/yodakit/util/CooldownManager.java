package de.paulgg.yodakit.util;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownManager {

    private final ConcurrentHashMap<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public void start(UUID uuid, long durationMillis) {
        cooldowns.put(uuid, System.currentTimeMillis() + durationMillis);
    }

    public long getRemainingMillis(UUID uuid) {
        long until = cooldowns.getOrDefault(uuid, 0L);
        long remaining = until - System.currentTimeMillis();

        if (remaining <= 0L) {
            cooldowns.remove(uuid);
            return 0L;
        }

        return remaining;
    }
}