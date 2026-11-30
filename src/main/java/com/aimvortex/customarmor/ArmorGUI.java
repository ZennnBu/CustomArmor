
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ArmorGUI {

    public static void open(Player player) {

        Inventory gui = Bukkit.createInventory(
                null, 54,
                ChatColor.DARK_PURPLE + "AimVortex CustomArmor"
        );

        gui.setItem(10, createItem(
                Material.DIAMOND_CHESTPLATE,
                "&bCustom Armor Sets",
                "&7Browse custom armor sets",
                "&eClick to explore"
        ));

        gui.setItem(12, createItem(
                Material.NETHER_STAR,
                "&dArmor Abilities",
                "&7Special armor abilities",
                "&eClick to explore"
        ));

        gui.setItem(14, createItem(
                Material.POTION,
                "&aArmor Effects",
                "&7Special armor effects",
                "&eClick to explore"
        ));

        gui.setItem(16, createItem(
                Material.ANVIL,
                "&6Armor Upgrades",
                "&7Upgrade your armor",
                "&eClick to explore"
        ));

        gui.setItem(30, createItem(
                Material.SMITHING_TABLE,
                "&5Armor Trims",
                "&7Customize armor trims",
                "&eClick to explore"
        ));

        gui.setItem(31, createItem(
                Material.NETHERITE_CHESTPLATE,
                "&6AimVortex Armor",
                "&7Your custom armor collection"
        ));

        gui.setItem(32, createItem(
                Material.BOOK,
                "&eInformation",
                "&7Explore AimVortex CustomArmor"
        ));

        ItemStack filler = createItem(
                Material.PURPLE_STAINED_GLASS_PANE,
                "&5 "
        );

        for (int i = 0; i < 54; i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }

        player.openInventory(gui);
    }

    private static ItemStack createItem(
            Material material, String name, String... lore) {

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));

            if (lore.length > 0) {
                meta.setLore(Arrays.stream(lore)
                        .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                        .toList());
            }

            item.setItemMeta(meta);
        }

        return item;
    }
}
