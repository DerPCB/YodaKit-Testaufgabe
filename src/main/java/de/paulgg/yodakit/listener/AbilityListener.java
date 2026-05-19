package de.paulgg.yodakit.listener;

import de.paulgg.yodakit.YodaKitPlugin;
import de.paulgg.yodakit.item.MagicSwordFactory;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public final class AbilityListener implements Listener {

    private final YodaKitPlugin plugin;

    public AbilityListener(YodaKitPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        if (!MagicSwordFactory.isMagicSword(event.getItem(), plugin.getMagicSwordKey())) {
            return;
        }

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        long remainingMillis = plugin.getCooldownManager().getRemainingMillis(uuid);
        if (remainingMillis > 0) {
            long remainingSeconds = Math.max(1L, TimeUnit.MILLISECONDS.toSeconds(remainingMillis) + 1);
            player.sendMessage(ChatColor.RED + "Die Fähigkeit ist noch " + remainingSeconds + "s auf Cooldown.");
            return;
        }

        plugin.getCooldownManager().start(uuid, plugin.getCooldownMillis());

        player.addPotionEffect(new PotionEffect(
                PotionEffectType.SPEED,
                plugin.getSpeedDurationSeconds() * 20,
                plugin.getSpeedAmplifier(),
                false,
                true,
                true
        ));

        Location effectLocation = player.getLocation().add(0.0, 1.0, 0.0);
        player.getWorld().spawnParticle(Particle.END_ROD, effectLocation, 30, 0.35, 0.45, 0.35, 0.02);
        player.sendMessage(ChatColor.GREEN + "Yodas Macht beschleunigt dich.");

        String playerName = player.getName();
        long now = System.currentTimeMillis();

        plugin.getDatabaseManager().incrementUsage(uuid, playerName, now).exceptionally(ex -> {
            plugin.getLogger().log(Level.SEVERE, "Konnte Nutzungsdaten nicht speichern für " + playerName, ex);
            return null;
        });
    }
}