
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

    private String mainTitle() {
        return color(CustomArmor.getInstance().getConfig()
                .getString("gui.title", "&8AimVortex CustomArmor"));
    }

    private String setsTitle() {
        return color("&8Custom Armor Sets");
    }

    public static void open(Player player) {
        new ArmorGUI().openMain(player);
    }

    private void openMain(Player player) {
        int size = Math.max(36, Math.min(54,
                CustomArmor.getInstance().getConfig()
                        .getInt("gui.size", 54)));

        size = ((size + 8) / 9) * 9;

        Inventory gui = Bukkit.createInventory(null, size, mainTitle());

        gui.setItem(10, createItem(Material.DIAMOND_CHESTPLATE,
                "&bCustom Armor Sets", "&7Browse custom armor sets"));

        gui.setItem(12, createItem(Material.NETHER_STAR,
                "&dArmor Abilities", "&7Special armor abilities"));

        gui.setItem(14, createItem(Material.POTION,
                "&aArmor Effects", "&7Special armor effects"));

        gui.setItem(16, createItem(Material.ANVIL,
                "&6Armor Upgrades", "&7Upgrade your armor"));

        gui.setItem(30, createItem(Material.SMITHING_TABLE,
                "&5Armor Trims", "&7Customize armor trims"));

        gui.setItem(31, createItem(Material.LEATHER_CHESTPLATE,
                "&a&lPreview Armor", "&7Temporarily equip White Armor",
                "&eDuration: "
                        + CustomArmor.getInstance().getConfig()
                        .getInt("preview.duration", 10) + " seconds",
                "&cNo armor powers"));

        gui.setItem(32, createItem(Material.BOOK,
                "&eInformation", "&7AimVortex CustomArmor"));

        fill(gui);
        player.openInventory(gui);
    }

    private void openSets(Player player) {
        Inventory gui = Bukkit.createInventory(
                null, 27, setsTitle()
        );

        gui.setItem(13, createItem(
                Material.LEATHER_CHESTPLATE,
                "&f&lWhite Armor Set",
                "&7White dyed leather armor",
                "&7Protection 20",
                "&7Configured armor powers",
                "&eClick to preview"
        ));

        gui.setItem(22, createItem(
                Material.ARROW, "&cBack", "&7Return to main menu"
        ));

        fill(gui);
        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();

        if (!title.equals(mainTitle()) && !title.equals(setsTitle())) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();

        if (title.equals(setsTitle())) {
            if (slot == 13) {
                player.closeInventory();
                CustomArmor.getInstance()
                        .getPreviewManager().startPreview(player);
            } else if (slot == 22) {
                openMain(player);
            }
            return;
        }

        switch (slot) {
            case 10 -> openSets(player);

            case 12 -> player.sendMessage(
                    color("&dArmor Abilities: &7Coming soon!")
            );

            case 14 -> player.sendMessage(
                    color("&aArmor Effects: &7Configured in config.yml")
            );

            case 16 -> player.sendMessage(
                    color("&6Armor Upgrades: &7Coming soon!")
            );

            case 30 -> player.sendMessage(
                    color("&5Armor Trims: &7Configured in config.yml")
            );

            case 31 -> {
                player.closeInventory();
                CustomArmor.getInstance()
                        .getPreviewManager().startPreview(player);
            }

            case 32 -> player.sendMessage(
                    color("&eAimVortex CustomArmor")
            );
        }
    }

    private static void fill(Inventory gui) {
        ItemStack filler = createItem(
                Material.PURPLE_STAINED_GLASS_PANE, "&5 "
        );

        for (int i = 0; i < gui.getSize(); i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
    }

    private static ItemStack createItem(
            Material material, String name, String... lore) {

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(color(name));
            meta.setLore(Arrays.stream(lore)
                    .map(ArmorGUI::color)
                    .toList());
            item.setItemMeta(meta);
        }

        return item;
    }

    private static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
