
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ArmorTrimGUI {

    private static final String PATTERN_TITLE =
            color("&8Select Trim Pattern");

    private static final String MATERIAL_TITLE =
            color("&8Select Trim Material");

    public static void open(Player player) {
        openPatterns(player);
    }

    private static void openPatterns(Player player) {

        FileConfiguration config =
                CustomArmor.getInstance().getConfig();

        List<String> patterns = config.getStringList(
                "armor.white.trim.available_patterns"
        );

        String selected = config.getString(
                "armor.white.trim.pattern", "SENTRY"
        );

        Inventory gui = Bukkit.createInventory(
                null, 27, PATTERN_TITLE
        );

        int slot = 0;

        for (String pattern : patterns) {

            if (slot >= 18) {
                break;
            }

            if (!isValidPattern(pattern)) {
                continue;
            }

            boolean active =
                    pattern.equalsIgnoreCase(selected);

            gui.setItem(slot++, item(
                    Material.SMITHING_TEMPLATE,
                    (active ? "&a&l" : "&d")
                            + pattern.toUpperCase(Locale.ROOT),
                    active
                            ? "&aCurrently Selected"
                            : "&7Click to select"
            ));
        }

        if (slot == 0) {
            gui.setItem(13, item(
                    Material.BARRIER,
                    "&cNo Valid Patterns"
            ));
        }

        gui.setItem(20, item(
                Material.GOLD_INGOT,
                "&6Select Trim Material",
                "&7Choose trim color/material"
        ));

        gui.setItem(22, item(
                Material.ARROW,
                "&cBack"
        ));

        fill(gui);
        player.openInventory(gui);
    }

    private static void openMaterials(Player player) {

        FileConfiguration config =
                CustomArmor.getInstance().getConfig();

        List<String> materials = config.getStringList(
                "armor.white.trim.available_materials"
        );

        String selected = config.getString(
                "armor.white.trim.material", "QUARTZ"
        );

        Inventory gui = Bukkit.createInventory(
                null, 27, MATERIAL_TITLE
        );

        int slot = 0;

        for (String material : materials) {

            if (slot >= 18) {
                break;
            }

            if (!isValidMaterial(material)) {
                continue;
            }

            boolean active =
                    material.equalsIgnoreCase(selected);

            gui.setItem(slot++, item(
                    Material.IRON_INGOT,
                    (active ? "&a&l" : "&b")
                            + material.toUpperCase(Locale.ROOT),
                    active
                            ? "&aCurrently Selected"
                            : "&7Click to select"
            ));
        }

        if (slot == 0) {
            gui.setItem(13, item(
                    Material.BARRIER,
                    "&cNo Valid Materials"
            ));
        }

        gui.setItem(22, item(
                Material.ARROW,
                "&cBack"
        ));

        fill(gui);
        player.openInventory(gui);
    }

    private static boolean isValidPattern(String name) {

        if (name == null || name.isBlank()) {
            return false;
        }

        try {
            return Registry.TRIM_PATTERN.get(
                    NamespacedKey.minecraft(
                            name.toLowerCase(Locale.ROOT)
                    )
            ) != null;

        } catch (Exception exception) {
            return false;
        }
    }

    private static boolean isValidMaterial(String name) {

        if (name == null || name.isBlank()) {
            return false;
        }

        try {
            return Registry.TRIM_MATERIAL.get(
                    NamespacedKey.minecraft(
                            name.toLowerCase(Locale.ROOT)
                    )
            ) != null;

        } catch (Exception exception) {
            return false;
        }
    }

    public static boolean handleClick(
            InventoryClickEvent event) {

        String title = event.getView().getTitle();

        if (!title.equals(PATTERN_TITLE)
                && !title.equals(MATERIAL_TITLE)) {
            return false;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return true;
        }

        int slot = event.getRawSlot();

        if (slot < 0 || slot >= event.getView()
                .getTopInventory().getSize()) {
            return true;
        }

        if (title.equals(PATTERN_TITLE)) {

            if (slot == 20) {
                openMaterials(player);
                return true;
            }

            if (slot == 22) {
                ArmorGUI.open(player);
                return true;
            }

            ItemStack clicked = event.getCurrentItem();

            if (clicked == null || !clicked.hasItemMeta()) {
                return true;
            }

            String pattern = ChatColor.stripColor(
                    clicked.getItemMeta().getDisplayName()
            );

            if (!isAllowed(
                    "armor.white.trim.available_patterns",
                    pattern)) {
                return true;
            }

            if (!isValidPattern(pattern)) {
                return true;
            }

            saveSelection(
                    "armor.white.trim.pattern",
                    pattern.toUpperCase(Locale.ROOT)
            );

            player.sendMessage(color(
                    "&aSelected trim pattern: &f" + pattern
            ));

            openPatterns(player);
            return true;
        }

        if (slot == 22) {
            openPatterns(player);
            return true;
        }

        ItemStack clicked = event.getCurrentItem();

        if (clicked == null || !clicked.hasItemMeta()) {
            return true;
        }

        String material = ChatColor.stripColor(
                clicked.getItemMeta().getDisplayName()
        );

        if (!isAllowed(
                "armor.white.trim.available_materials",
                material)) {
            return true;
        }

        if (!isValidMaterial(material)) {
            return true;
        }

        saveSelection(
                "armor.white.trim.material",
                material.toUpperCase(Locale.ROOT)
        );

        player.sendMessage(color(
                "&aSelected trim material: &f" + material
        ));

        openPatterns(player);
        return true;
    }

    private static boolean isAllowed(
            String path,
            String value) {

        for (String allowed :
                CustomArmor.getInstance().getConfig()
                        .getStringList(path)) {

            if (allowed.equalsIgnoreCase(value)) {
                return true;
            }
        }

        return false;
    }

    private static void saveSelection(
            String path,
            String value) {

        CustomArmor plugin = CustomArmor.getInstance();

        plugin.getConfig().set(path, value);
        plugin.saveConfig();
    }

    private static void fill(Inventory gui) {

        ItemStack filler = item(
                Material.PURPLE_STAINED_GLASS_PANE,
                "&5 "
        );

        for (int i = 0; i < gui.getSize(); i++) {

            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
    }

    private static ItemStack item(
            Material material,
            String name,
            String... lore) {

        ItemStack item = new ItemStack(material);

        ItemMeta meta = item.getItemMeta();

        if (meta != null) {

            meta.setDisplayName(color(name));

            List<String> lines = new ArrayList<>();

            for (String line : lore) {
                lines.add(color(line));
            }

            meta.setLore(lines);

            item.setItemMeta(meta);
        }

        return item;
    }

    private static String color(String text) {

        return ChatColor.translateAlternateColorCodes(
                '&', text
        );
    }
}
