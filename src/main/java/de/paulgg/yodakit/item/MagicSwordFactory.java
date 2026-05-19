package de.paulgg.yodakit.item;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public final class MagicSwordFactory {

    private MagicSwordFactory() {
    }

    public static ItemStack createMagicSword(NamespacedKey key) {
        ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Magisches Schwert");
        meta.setLore(List.of(
                ChatColor.GRAY + "Rechtsklick: Yoda-Schub",
                ChatColor.DARK_GRAY + "Gibt dir kurz Speed II"
        ));
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);

        item.setItemMeta(meta);
        return item;
    }

    public static boolean isMagicSword(ItemStack item, NamespacedKey key) {
        if (item == null || item.getType() != Material.DIAMOND_SWORD || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }
}