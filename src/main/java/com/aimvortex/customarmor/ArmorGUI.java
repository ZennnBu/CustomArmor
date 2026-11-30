
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class ArmorGUI implements Listener {

    private String getTitle() {
        return ChatColor.translateAlternateColorCodes(
                '&',
                CustomArmor.getInstance().getConfig()
                        .getString("gui.title", "&8AimVortex CustomArmor")
        );
    }

    public static void open(Player player) {
        ArmorGUI guiHandler = new ArmorGUI();
        int size = CustomArmor.getInstance().getConfig()
                .getInt("gui.size", 54);

        size = Math.max(9, Math.min(54, size));
        size = ((size + 8) / 9) * 9;

        Inventory gui = Bukkit.createInventory(
                null, size, guiHandler.getTitle()
        );

        gui.setItem(10, createItem(
                Material.DIAMOND_CHESTPLATE,
                "&bCustom Armor Sets",
                "&7Browse custom armor sets"
        ));

        gui.setItem(12, createItem(
                Material.NETHER_STAR,
                "&dArmor Abilities",
                "&7Special armor abilities"
        ));

        gui.setItem(14, createItem(
                Material.POTION,
                "&aArmor Effects",
                "&7Special armor effects"
        ));

        gui.setItem(16, createItem(
                Material.ANVIL,
                "&6Armor Upgrades",
                "&7Upgrade your armor"
        ));

        gui.setItem(30, createItem(
                Material.SMITHING_TABLE,
                "&5Armor Trims",
                "&7Customize armor trims"
        ));

        gui.setItem(31, createItem(
                Material.LEATHER_CHESTPLATE,
                "&a&lPreview Armor",
                "&7Temporarily equip White Armor",
                "&eDuration: 10 seconds",
                "&cNo armor powers"
        ));

        gui.setItem(32, createItem(
                Material.BOOK,
                "&eInformation",
                "&7AimVortex CustomArmor"
        ));

        ItemStack filler = createItem(
                Material.PURPLE_STAINED_GLASS_PANE, "&5 "
        );

        for (int i = 0; i < size; i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        if (!event.getView().getTitle().equals(getTitle())) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        switch (event.getRawSlot()) {
            case 10 -> player.sendMessage(
                    ChatColor.AQUA + "Available Set: White Armor"
            );

            case 12 -> player.sendMessage(
                    ChatColor.LIGHT_PURPLE + "Armor Abilities"
            );

            case 14 -> player.sendMessage(
                    ChatColor.GREEN + "Armor Effects"
            );

            case 16 -> player.sendMessage(
                    ChatColor.GOLD + "Armor Upgrade System"
            );

            case 30 -> player.sendMessage(
                    ChatColor.DARK_PURPLE + "Armor Trim Customization"
            );

            case 31 -> {
                player.closeInventory();
                CustomArmor.getInstance()
                        .getPreviewManager()
                        .startPreview(player);
            }

            case 32 -> player.sendMessage(
                    ChatColor.YELLOW + "AimVortex CustomArmor"
            );
        }
    }

    private static ItemStack createItem(
            Material material, String name, String... lore) {

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(
                    ChatColor.translateAlternateColorCodes('&', name)
            );

            meta.setLore(Arrays.stream(lore)
                    .map(line ->
                            ChatColor.translateAlternateColorCodes('&', line))
                    .toList());

            item.setItemMeta(meta);
        }

        return item;
    }
}
