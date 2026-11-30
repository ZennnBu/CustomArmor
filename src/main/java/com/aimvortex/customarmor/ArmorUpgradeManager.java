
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
                    CustomArmor.getInstance(),
                    "armor_upgrade"
            );

    public static boolean isCustomArmor(ItemStack item) {
        return ArmorManager.isCustomArmor(item);
    }

    public static int getLevel(ItemStack item) {

        if (!isCustomArmor(item)) {
            return 0;
        }

        return item.getItemMeta()
                .getPersistentDataContainer()
                .getOrDefault(
                        UPGRADE_KEY,
                        PersistentDataType.INTEGER,
                        0
                );
    }

    public static int getCost(int nextLevel) {

        int baseCost = Math.max(
                1,
                CustomArmor.getInstance().getConfig()
                        .getInt("upgrades.base_diamond_cost", 2)
        );

        return baseCost * Math.max(1, nextLevel);
    }

    public static boolean upgrade(Player player) {

        var config = CustomArmor.getInstance().getConfig();

        if (!config.getBoolean("upgrades.enabled", true)) {
            player.sendMessage(ChatColor.RED
                    + "Armor upgrades are disabled!");
            return false;
        }

        ItemStack item =
                player.getInventory().getItemInMainHand();

        if (!isCustomArmor(item)) {
            player.sendMessage(ChatColor.RED
                    + "Hold CustomArmor in your main hand!");
            return false;
        }

        int currentLevel = getLevel(item);

        int maxLevel = Math.max(
                1,
                config.getInt("upgrades.max_level", 5)
        );

        if (currentLevel >= maxLevel) {
            player.sendMessage(ChatColor.RED
                    + "Maximum upgrade level reached!");
            return false;
        }

        int nextLevel = currentLevel + 1;
        int cost = getCost(nextLevel);

        ItemStack diamonds =
                new ItemStack(Material.DIAMOND, cost);

        if (!player.getInventory().containsAtLeast(
                diamonds, cost)) {
            player.sendMessage(ChatColor.RED
                    + "You need " + cost + " diamonds!");
            return false;
        }

        Enchantment protection =
                Registry.ENCHANTMENT.get(
                        NamespacedKey.minecraft("protection")
                );

        if (protection == null) {
            player.sendMessage(ChatColor.RED
                    + "Protection enchantment unavailable!");
            return false;
        }

        int baseProtection = Math.max(
                0,
                config.getInt(
                        "armor.white.enchantments.PROTECTION", 20
                )
        );

        int bonusPerLevel = Math.max(
                0,
                config.getInt(
                        "upgrades.protection_bonus_per_level", 2
                )
        );

        int newProtection =
                baseProtection + (nextLevel * bonusPerLevel);

        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return false;
        }

        player.getInventory().removeItem(diamonds);

        meta.getPersistentDataContainer().set(
                UPGRADE_KEY,
                PersistentDataType.INTEGER,
                nextLevel
        );

        meta.addEnchant(
                protection,
                newProtection,
                true
        );

        List<String> lore = meta.hasLore()
                ? new ArrayList<>(meta.getLore())
                : new ArrayList<>();

        lore.removeIf(line ->
                ChatColor.stripColor(line)
                        .startsWith("Upgrade Level:")
        );

        lore.add(ChatColor.GOLD
                + "Upgrade Level: "
                + nextLevel + "/" + maxLevel);

        meta.setLore(lore);
        item.setItemMeta(meta);

        player.sendMessage(ChatColor.GREEN
                + "Armor upgraded to level "
                + nextLevel + "/" + maxLevel + "!");

        return true;
    }
}
