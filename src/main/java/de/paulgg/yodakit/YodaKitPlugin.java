package de.paulgg.yodakit;

import de.paulgg.yodakit.command.YodaKitCommand;
import de.paulgg.yodakit.command.YodaStatsCommand;
import de.paulgg.yodakit.data.DatabaseManager;
import de.paulgg.yodakit.listener.AbilityListener;
import de.paulgg.yodakit.util.CooldownManager;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class YodaKitPlugin extends JavaPlugin {

    private NamespacedKey magicSwordKey;
    private CooldownManager cooldownManager;
    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.magicSwordKey = new NamespacedKey(this, "magic_sword");
        this.cooldownManager = new CooldownManager();
        this.databaseManager = new DatabaseManager(this);
        this.databaseManager.initialize();

        PluginCommand yodaKit = Objects.requireNonNull(getCommand("yodakit"));
        PluginCommand yodaStats = Objects.requireNonNull(getCommand("yodastats"));

        yodaKit.setExecutor(new YodaKitCommand(this));
        yodaStats.setExecutor(new YodaStatsCommand(this));

        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);
        getLogger().info("YodaKit aktiviert.");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.shutdown();
        }
    }

    public NamespacedKey getMagicSwordKey() {
        return magicSwordKey;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public long getCooldownMillis() {
        long seconds = Math.max(1L, getConfig().getLong("cooldown-seconds", 30L));
        return seconds * 1000L;
    }

    public int getSpeedDurationSeconds() {
        return Math.max(1, getConfig().getInt("ability.speed-duration-seconds", 5));
    }

    public int getSpeedAmplifier() {
        return Math.max(0, getConfig().getInt("ability.speed-amplifier", 1));
    }
}