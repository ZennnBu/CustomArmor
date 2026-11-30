
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;

public class ArmorPowerManager {

    public static boolean hasFullWhiteSet(Player player) {
        if (CustomArmor.getInstance().getPreviewManager()
                .isPreviewing(player)) {
            return false;
        }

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
        var config = CustomArmor.getInstance().getConfig();

        if (!config.getBoolean("armor.white.powers.enabled", true)) {
            return;
        }

        if (!hasFullWhiteSet(player)) return;

        var effects = config.getConfigurationSection(
                "armor.white.powers.effects"
        );

        if (effects == null) return;

        for (String key : effects.getKeys(false)) {
            try {
                var type = Registry.POTION_EFFECT_TYPE.get(
                        NamespacedKey.minecraft(key.toLowerCase())
                );

                if (type == null) continue;

                int amplifier = Math.max(
                        0, effects.getInt(key + ".amplifier", 0)
                );

                player.addPotionEffect(new PotionEffect(
                        type, 60, amplifier, true, false, true
                ));

            } catch (Exception exception) {
                CustomArmor.getInstance().getLogger().warning(
                        "Invalid armor power effect: " + key
                );
            }
        }
    }

    public static void checkAllPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            checkPlayer(player);
        }
    }
}
