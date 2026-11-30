
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ArmorPowerManager {

    public static boolean hasFullWhiteSet(Player player) {

        if (CustomArmor.getInstance()
                .getPreviewManager().isPreviewing(player)) {
            return false;
        }

        if (!CustomArmor.getInstance().getConfig()
                .getBoolean("armor.white.enabled", true)) {
            return false;
        }

        ItemStack[] armor =
                player.getInventory().getArmorContents();

        if (armor.length != 4) {
            return false;
        }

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

        Set<PotionEffectType> activeEffects =
                new HashSet<>();

        applyConfiguredEffects(
                player,
                "armor.white.powers",
                activeEffects
        );

        applyConfiguredEffects(
                player,
                "armor.white.abilities",
                activeEffects
        );
    }

    private static void applyConfiguredEffects(
            Player player,
            String path,
            Set<PotionEffectType> activeEffects) {

        var config =
                CustomArmor.getInstance().getConfig();

        if (!config.getBoolean(path + ".enabled", true)) {
            return;
        }

        if (config.getBoolean(
                path + ".full_set_required", true)
                && !hasFullWhiteSet(player)) {
            return;
        }

        var section =
                config.getConfigurationSection(path + ".effects");

        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {

            try {
                PotionEffectType type =
                        Registry.POTION_EFFECT_TYPE.get(
                                NamespacedKey.minecraft(
                                        key.toLowerCase(Locale.ROOT)
                                )
                        );

                if (type == null) {
                    CustomArmor.getInstance().getLogger().warning(
                            "Invalid armor effect: " + key
                    );
                    continue;
                }

                int amplifier = Math.max(
                        0,
                        section.getInt(
                                key + ".amplifier", 0
                        )
                );

                activeEffects.add(type);

                player.addPotionEffect(
                        new PotionEffect(
                                type,
                                60,
                                amplifier,
                                true,
                                false,
                                true
                        )
                );

            } catch (Exception exception) {
                CustomArmor.getInstance().getLogger().warning(
                        "Could not apply armor effect: " + key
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
