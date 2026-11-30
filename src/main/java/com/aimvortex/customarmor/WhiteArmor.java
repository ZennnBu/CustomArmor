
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

        ConfigurationSection enchantments =
                config.getConfigurationSection("enchantments");

        if (enchantments != null) {
            for (String key : enchantments.getKeys(false)) {
                try {
                    NamespacedKey enchantKey =
                            NamespacedKey.minecraft(key.toLowerCase());

                    Enchantment enchantment =
                            Registry.ENCHANTMENT.get(enchantKey);

                    int level = enchantments.getInt(key);

                    if (enchantment != null && level > 0) {
                        meta.addEnchant(enchantment, level, true);
                    }
                } catch (Exception exception) {
                    CustomArmor.getInstance().getLogger()
                            .warning("Invalid enchantment: " + key);
                }
            }
        }

        if (config.getBoolean("trim.enabled", true)) {
            try {
                TrimMaterial trimMaterial = TrimMaterial.valueOf(
                        config.getString("trim.material", "QUARTZ")
                                .toUpperCase()
                );

                TrimPattern trimPattern = TrimPattern.valueOf(
                        config.getString("trim.pattern", "SENTRY")
                                .toUpperCase()
                );

                meta.setTrim(new ArmorTrim(trimMaterial, trimPattern));

            } catch (IllegalArgumentException exception) {
                CustomArmor.getInstance().getLogger()
                        .warning("Invalid armor trim configuration!");
            }
        }

        item.setItemMeta(meta);
        return item;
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
