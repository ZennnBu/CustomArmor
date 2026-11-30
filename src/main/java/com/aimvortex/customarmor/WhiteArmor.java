
package com.aimvortex.customarmor;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.persistence.PersistentDataType;

import java.util.Locale;

public class WhiteArmor {

    public static ItemStack create(Material material) {

        ItemStack item = new ItemStack(material);

        if (!(item.getItemMeta() instanceof LeatherArmorMeta meta)) {
            return item;
        }

        CustomArmor plugin = CustomArmor.getInstance();

        ConfigurationSection config =
                plugin.getConfig().getConfigurationSection(
                        "armor.white"
                );

        if (config == null
                || !config.getBoolean("enabled", true)) {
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
                ChatColor.translateAlternateColorCodes(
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
                                            key.toLowerCase(Locale.ROOT)
                                    )
                            );

                    int level = enchantments.getInt(key);

                    if (enchantment != null && level > 0) {
                        meta.addEnchant(enchantment, level, true);
                    } else {
                        plugin.getLogger().warning(
                                "Invalid enchantment: " + key
                        );
                    }

                } catch (Exception exception) {
                    plugin.getLogger().warning(
                            "Could not apply enchantment: " + key
                    );
                }
            }
        }

        item.setItemMeta(meta);

        if (item.getItemMeta() instanceof ArmorMeta armorMeta) {
            applyTrim(armorMeta, config);
            item.setItemMeta(armorMeta);
        }

        meta = (LeatherArmorMeta) item.getItemMeta();

        meta.getPersistentDataContainer().set(
                plugin.getArmorKey(),
                PersistentDataType.STRING,
                "white"
        );

        item.setItemMeta(meta);

        return item;
    }

    private static void applyTrim(
            ArmorMeta meta,
            ConfigurationSection config) {

        CustomArmor plugin = CustomArmor.getInstance();

        if (!config.getBoolean("trim.enabled", true)) {
            return;
        }

        try {
            String materialName =
                    config.getString("trim.material", "QUARTZ");

            String patternName =
                    config.getString("trim.pattern", "SENTRY");

            TrimMaterial trimMaterial =
                    Registry.TRIM_MATERIAL.get(
                            NamespacedKey.minecraft(
                                    materialName.toLowerCase(Locale.ROOT)
                            )
                    );

            TrimPattern trimPattern =
                    Registry.TRIM_PATTERN.get(
                            NamespacedKey.minecraft(
                                    patternName.toLowerCase(Locale.ROOT)
                            )
                    );

            if (trimMaterial == null || trimPattern == null) {
                plugin.getLogger().warning(
                        "Invalid armor trim: "
                                + materialName + " / " + patternName
                );
                return;
            }

            meta.setTrim(
                    new ArmorTrim(trimMaterial, trimPattern)
            );

        } catch (Exception exception) {
            plugin.getLogger().warning(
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
