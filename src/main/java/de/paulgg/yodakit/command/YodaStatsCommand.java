package de.paulgg.yodakit.command;

import de.paulgg.yodakit.YodaKitPlugin;
import de.paulgg.yodakit.data.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;

public final class YodaStatsCommand implements CommandExecutor {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withLocale(Locale.GERMANY)
                    .withZone(ZoneId.systemDefault());

    private final YodaKitPlugin plugin;

    public YodaStatsCommand(YodaKitPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Benutzung: /yodastats <spieler>");
            return true;
        }

        String targetName = args[0];

        plugin.getDatabaseManager().getStatsByName(targetName).thenAccept(optionalStats ->
                Bukkit.getScheduler().runTask(plugin, () -> sendStats(sender, targetName, optionalStats))
        ).exceptionally(ex -> {
            plugin.getLogger().log(Level.SEVERE, "Fehler beim Laden der Stats für " + targetName, ex);
            Bukkit.getScheduler().runTask(plugin, () ->
                    sender.sendMessage(ChatColor.RED + "Beim Laden der Stats ist ein DB-Fehler aufgetreten."));
            return null;
        });

        sender.sendMessage(ChatColor.GRAY + "Lade Stats für " + targetName + "...");
        return true;
    }

    private void sendStats(CommandSender sender, String searchedName, Optional<PlayerStats> optionalStats) {
        if (optionalStats.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "Keine Stats für " + searchedName + " gefunden.");
            return;
        }

        PlayerStats stats = optionalStats.get();
        String lastUsedText = stats.lastUsed() <= 0
                ? "nie"
                : FORMATTER.format(Instant.ofEpochMilli(stats.lastUsed()));

        sender.sendMessage(ChatColor.GOLD + "Stats für " + stats.lastName() + ":");
        sender.sendMessage(ChatColor.YELLOW + "UUID: " + ChatColor.WHITE + stats.uuid());
        sender.sendMessage(ChatColor.YELLOW + "Nutzungen: " + ChatColor.WHITE + stats.usageCount());
        sender.sendMessage(ChatColor.YELLOW + "Zuletzt benutzt: " + ChatColor.WHITE + lastUsedText);
    }
}