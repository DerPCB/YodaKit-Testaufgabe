package de.paulgg.yodakit.command;

import de.paulgg.yodakit.YodaKitPlugin;
import de.paulgg.yodakit.item.MagicSwordFactory;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class YodaKitCommand implements CommandExecutor {

    private final YodaKitPlugin plugin;

    public YodaKitCommand(YodaKitPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Diesen Command kann nur ein Spieler benutzen.");
            return true;
        }

        ItemStack sword = MagicSwordFactory.createMagicSword(plugin.getMagicSwordKey());
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(sword);

        if (!leftover.isEmpty()) {
            leftover.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        }

        player.sendMessage(ChatColor.AQUA + "Du hast das Magische Schwert erhalten.");
        return true;
    }
}