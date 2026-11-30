
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ArmorPowerManager {

    private static final Map<UUID, Set<PotionEffectType>> ACTIVE_EFFECTS =
            new HashMap<>();

    public static boolean hasFullWhiteSet(Player player) {
        if (CustomArmor.getInstance().getPreviewManager()
                .isPreviewing(player)) {
            return false;
        }

        ItemStack[] armor = player.getInventory().getArmorContents();

        if (armor.length != 4) return false;

        for (ItemStack item : armor) {
            if (!ArmorManager.isCustomArmor(item)) return false;
        }

        return true;
    }

    public static void checkPlayer(Player player) {
        var config = CustomArmor.getInstance().getConfig();

        Set<PotionEffectType> wanted = new HashSet<>();

        if (hasFullWhiteSet(player)) {
            addConfiguredEffects(
                    player,
                    "armor.white.powers",
                    wanted
            );

            addConfiguredEffects(
                    player,
                    "armor.white.abilities",
                    wanted
            );
        }

        UUID uuid = player.getUniqueId();

        Set<PotionEffectType> previous =
                ACTIVE_EFFECTS.getOrDefault(uuid, new HashSet<>());

        Set<PotionEffectType> removed = new HashSet<>(previous);
        removed.removeAll(wanted);

        for (PotionEffectType type : removed) {
            player.removePotionEffect(type);
        }

        ACTIVE_EFFECTS.put(uuid, wanted);
    }

    private static void addConfiguredEffects(
            Player player,
            String path,
            Set<PotionEffectType> active) {

        var config = CustomArmor.getInstance().getConfig();

        if (!config.getBoolean(path + ".enabled", true)) return;

        if (config.getBoolean(path + ".full_set_required", true)
                && !hasFullWhiteSet(player)) {
            return;
        }

        var section = config.getConfigurationSection(path + ".effects");

        if (section == null) return;

        for (String key : section.getKeys(false)) {
            try {
                PotionEffectType type = Registry.POTION_EFFECT_TYPE.get(
                        NamespacedKey.minecraft(key.toLowerCase())
                );

                if (type == null) continue;

                int amplifier = Math.max(
                        0, section.getInt(key + ".amplifier", 0)
                );

                active.add(type);

                player.addPotionEffect(new PotionEffect(
                        type, 60, amplifier, true, false, true
                ));

            } catch (Exception exception) {
                CustomArmor.getInstance().getLogger().warning(
                        "Invalid armor effect: " + key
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
