
package com.aimvortex.customarmor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

public class ArmorManager {

    private static final String ARMOR_ID = "white";

    public static ItemStack getArmor(String armorName, String piece) {

        if (armorName == null || piece == null) {
            return null;
        }

        if (!armorName.toLowerCase(Locale.ROOT).equals(ARMOR_ID)) {
            return null;
        }

        Material material = switch (piece.toLowerCase(Locale.ROOT)) {
            case "helmet" -> Material.LEATHER_HELMET;
            case "chestplate" -> Material.LEATHER_CHESTPLATE;
            case "leggings" -> Material.LEATHER_LEGGINGS;
            case "boots" -> Material.LEATHER_BOOTS;
            default -> null;
        };

        if (material == null) {
            return null;
        }

        return WhiteArmor.create(material);
    }

    public static ItemStack[] getFullSet(String armorName) {

        if (armorName == null ||
                !armorName.toLowerCase(Locale.ROOT).equals(ARMOR_ID)) {
            return new ItemStack[0];
        }

        return WhiteArmor.createFullSet();
    }

    public static boolean isCustomArmor(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return false;
        }

        return item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer()
                .has(CustomArmor.getInstance().getArmorKey());
    }
}
