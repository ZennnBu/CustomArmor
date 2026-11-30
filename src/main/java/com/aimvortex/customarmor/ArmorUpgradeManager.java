
package com.aimvortex.customarmor;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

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

        return item.getItemMeta().getPersistentDataContainer()
                .getOrDefault(
                        UPGRADE_KEY,
                        PersistentDataType.INTEGER,
                        0
                );
    }

    public static int getCost(int nextLevel) {
        return nextLevel * 2;
    }

    public static boolean upgrade(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!isCustomArmor(item)) {
            player.sendMessage(ChatColor.RED
                    + "Hold CustomArmor in your main hand!");
            return false;
        }

        int currentLevel = getLevel(item);

        if (currentLevel >= 5) {
            player.sendMessage(ChatColor.RED
                    + "Maximum upgrade level reached!");
            return false;
        }

        int nextLevel = currentLevel + 1;
        int cost = getCost(nextLevel);

        ItemStack diamonds = new ItemStack(Material.DIAMOND, cost);

        if (!player.getInventory().containsAtLeast(diamonds, cost)) {
            player.sendMessage(ChatColor.RED
                    + "You need " + cost + " diamonds!");
            return false;
        }

        Enchantment protection = Registry.ENCHANTMENT.get(
                NamespacedKey.minecraft("protection")
        );

        if (protection == null) {
            player.sendMessage(ChatColor.RED
                    + "Protection enchantment unavailable!");
            return false;
        }

        player.getInventory().removeItem(diamonds);

        ItemMeta meta = item.getItemMeta();

        meta.getPersistentDataContainer().set(
                UPGRADE_KEY,
                PersistentDataType.INTEGER,
                nextLevel
        );

        meta.addEnchant(
                protection,
                20 + (nextLevel * 2),
                true
        );

        List<String> lore = meta.hasLore()
                ? new ArrayList<>(meta.getLore())
                : new ArrayList<>();

        lore.removeIf(line ->
                ChatColor.stripColor(line)
                        .startsWith("Upgrade Level:"));

        lore.add(ChatColor.GOLD
                + "Upgrade Level: " + nextLevel + "/5");

        meta.setLore(lore);
        item.setItemMeta(meta);

        player.sendMessage(ChatColor.GREEN
                + "Armor upgraded to level " + nextLevel + "!");

        return true;
    }
}
