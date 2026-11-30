
package com.aimvortex.customarmor;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class ArmorUpgradeManager {

    private static final NamespacedKey UPGRADE_KEY =
            new NamespacedKey(
                    CustomArmor.getInstance(), "armor_upgrade"
            );

    public static boolean isCustomArmor(ItemStack item) {
        return ArmorManager.isCustomArmor(item);
    }

    public static int getLevel(ItemStack item) {
        if (!isCustomArmor(item)) return 0;

        ItemMeta meta = item.getItemMeta();

        return meta.getPersistentDataContainer().getOrDefault(
                UPGRADE_KEY,
                PersistentDataType.INTEGER,
                0
        );
    }

    public static boolean upgrade(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!isCustomArmor(item)) {
            player.sendMessage(ChatColor.RED
                    + "Hold a CustomArmor piece in your main hand!");
            return false;
        }

        int currentLevel = getLevel(item);

        if (currentLevel >= 5) {
            player.sendMessage(ChatColor.RED
                    + "This armor has reached maximum upgrade level!");
            return false;
        }

        int nextLevel = currentLevel + 1;

        ItemMeta meta = item.getItemMeta();

        meta.getPersistentDataContainer().set(
                UPGRADE_KEY,
                PersistentDataType.INTEGER,
                nextLevel
        );

        meta.setDisplayName(
                ChatColor.GOLD + "Level " + nextLevel
                        + " " + ChatColor.stripColor(
                                meta.hasDisplayName()
                                        ? meta.getDisplayName()
                                        : "Custom Armor"
                        )
        );

        item.setItemMeta(meta);

        player.sendMessage(ChatColor.GREEN
                + "Armor upgraded to level " + nextLevel + "!");

        return true;
    }

    public static boolean isUpgradeMaterial(ItemStack item) {
        return item != null && item.getType() == Material.DIAMOND;
    }
}
