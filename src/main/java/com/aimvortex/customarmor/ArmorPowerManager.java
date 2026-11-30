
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
            if (!ArmorManager.isCustomArmor(item)) {
                return false;
            }
        }

        return true;
    }

    public static void checkPlayer(Player player) {
        var config = CustomArmor.getInstance().getConfig();
        UUID uuid = player.getUniqueId();

        Set<PotionEffectType> previous =
                ACTIVE_EFFECTS.getOrDefault(uuid, new HashSet<>());

        if (!config.getBoolean("armor.white.powers.enabled", true)
                || !hasFullWhiteSet(player)) {
            removeEffects(player, previous);
            ACTIVE_EFFECTS.remove(uuid);
            return;
        }

        var effects = config.getConfigurationSection(
                "armor.white.powers.effects"
        );

        Set<PotionEffectType> current = new HashSet<>();

        if (effects != null) {
            for (String key : effects.getKeys(false)) {
                try {
                    PotionEffectType type = Registry.POTION_EFFECT_TYPE.get(
                            NamespacedKey.minecraft(key.toLowerCase())
                    );

                    if (type == null) continue;

                    int amplifier = Math.max(
                            0, effects.getInt(key + ".amplifier", 0)
                    );

                    current.add(type);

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

        Set<PotionEffectType> removed = new HashSet<>(previous);
        removed.removeAll(current);

        removeEffects(player, removed);

        ACTIVE_EFFECTS.put(uuid, current);
    }

    private static void removeEffects(
            Player player, Set<PotionEffectType> effects) {
        for (PotionEffectType type : effects) {
            player.removePotionEffect(type);
        }
    }

    public static void checkAllPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            checkPlayer(player);
        }
    }
}
