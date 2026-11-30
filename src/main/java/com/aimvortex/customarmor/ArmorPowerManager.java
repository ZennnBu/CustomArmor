
package com.aimvortex.customarmor;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ArmorPowerManager {

    public static boolean hasFullWhiteSet(Player player) {
        ItemStack[] armor = player.getInventory().getArmorContents();

        if (armor.length != 4) return false;

        for (ItemStack item : armor) {
            if (!ArmorManager.isCustomArmor(item)) {
                return false;
            }
        }

        return true;
    }

    public static void checkPlayer(Player player) {
        if (!hasFullWhiteSet(player)) {
            return;
        }

        // Custom armor powers will be added here.
    }
}
