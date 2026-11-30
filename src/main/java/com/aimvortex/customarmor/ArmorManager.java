
package com.aimvortex.customarmor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Locale;

public class ArmorManager {

    public static ItemStack getArmor(
            String armorName,
            String piece
    ) {
        if (armorName == null || piece == null) {
            return null;
        }

        if (!armorName.equalsIgnoreCase("white")) {
            return null;
        }

        Material material = switch (
                piece.toLowerCase(Locale.ROOT)
        ) {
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

        if (armorName == null
                || !armorName.equalsIgnoreCase("white")) {
            return new ItemStack[0];
        }

        return WhiteArmor.createFullSet();
    }

    public static boolean isCustomArmor(ItemStack item) {

        if (item == null || item.getType().isAir()
                || !item.hasItemMeta()) {
            return false;
        }

        String armorType = item.getItemMeta()
                .getPersistentDataContainer()
                .get(
                        CustomArmor.getInstance().getArmorKey(),
                        PersistentDataType.STRING
                );

        return "white".equalsIgnoreCase(armorType);
    }
}
