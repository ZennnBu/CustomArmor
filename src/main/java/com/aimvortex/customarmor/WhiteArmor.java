
package com.aimvortex.customarmor;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.persistence.PersistentDataType;

public class WhiteArmor {

    public static ItemStack create(Material material) {
        ItemStack item = new ItemStack(material);

        if (!(item.getItemMeta() instanceof LeatherArmorMeta meta)) {
            return item;
        }

        ConfigurationSection config =
                CustomArmor.getInstance().getConfig()
                        .getConfigurationSection("armor.white");

        if (config == null || !config.getBoolean("enabled", true)) {
            return item;
        }

        meta.setColor(Color.WHITE);

        String piece = switch (material) {
            case LEATHER_HELMET -> "helmet";
            case LEATHER_CHESTPLATE -> "chestplate";
            case LEATHER_LEGGINGS -> "leggings";
            case LEATHER_BOOTS -> "boots";
            default -> "armor";
        };

        String displayName = config.getString(
                "pieces." + piece + ".name",
                "&fWhite " + piece
        );

        meta.setDisplayName(
                org.bukkit.ChatColor.translateAlternateColorCodes(
                        '&', displayName
                )
        );

        ConfigurationSection enchantments =
                config.getConfigurationSection("enchantments");

        if (enchantments != null) {
            for (String key : enchantments.getKeys(false)) {
                try {
                    Enchantment enchantment =
                            Registry.ENCHANTMENT.get(
                                    NamespacedKey.minecraft(
                                            key.toLowerCase()
                                    )
                            );

                    int level = enchantments.getInt(key);

                    if (enchantment != null && level > 0) {
                        meta.addEnchant(enchantment, level, true);
                    } else {
                        CustomArmor.getInstance().getLogger()
                                .warning("Invalid enchantment: " + key);
                    }
                } catch (Exception exception) {
                    CustomArmor.getInstance().getLogger()
                            .warning("Invalid enchantment: " + key);
                }
            }
        }

        applyTrim(meta, config);

        meta.getPersistentDataContainer().set(
                CustomArmor.getInstance().getArmorKey(),
                PersistentDataType.STRING,
                "white"
        );

        item.setItemMeta(meta);
        return item;
    }

    private static void applyTrim(
            LeatherArmorMeta meta,
            ConfigurationSection config) {

        if (!config.getBoolean("trim.enabled", true)) return;

        try {
            String materialName =
                    config.getString("trim.material", "QUARTZ");

            String patternName =
                    config.getString("trim.pattern", "SENTRY");

            TrimMaterial trimMaterial = Registry.TRIM_MATERIAL.get(
                    NamespacedKey.minecraft(materialName.toLowerCase())
            );

            TrimPattern trimPattern = Registry.TRIM_PATTERN.get(
                    NamespacedKey.minecraft(patternName.toLowerCase())
            );

            if (trimMaterial == null || trimPattern == null) {
                CustomArmor.getInstance().getLogger().warning(
                        "Invalid armor trim: " + materialName
                                + " / " + patternName
                );
                return;
            }

            meta.setTrim(new ArmorTrim(trimMaterial, trimPattern));

        } catch (Exception exception) {
            CustomArmor.getInstance().getLogger().warning(
                    "Could not apply armor trim: "
                            + exception.getMessage()
            );
        }
    }

    public static ItemStack[] createFullSet() {
        return new ItemStack[] {
                create(Material.LEATHER_HELMET),
                create(Material.LEATHER_CHESTPLATE),
                create(Material.LEATHER_LEGGINGS),
                create(Material.LEATHER_BOOTS)
        };
    }
}
