
package com.aimvortex.customarmor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.Color;
import org.bukkit.enchantments.Enchantment;

public class WhiteArmor {

    public static ItemStack create(Material material) {

        ItemStack item = new ItemStack(material);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();

        if (meta == null) return item;

        meta.setColor(Color.WHITE);

        meta.addEnchant(Enchantment.PROTECTION, 20, true);
        meta.addEnchant(Enchantment.UNBREAKING, 10, true);

        meta.setTrim(new ArmorTrim(
                TrimMaterial.QUARTZ,
                TrimPattern.SENTRY
        ));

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
