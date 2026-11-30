
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ArmorGUI implements Listener {

    private String mainTitle() {
        return color(CustomArmor.getInstance().getConfig()
                .getString("gui.title", "&8AimVortex CustomArmor"));
    }

    private String setsTitle() {
        return color("&8Custom Armor Sets");
    }

    private String abilitiesTitle() {
        return color("&8Armor Abilities");
    }

    private String effectsTitle() {
        return color("&8Armor Effects");
    }

    private String upgradesTitle() {
        return color("&8Armor Upgrades");
    }

    public static void open(Player player) {
        new ArmorGUI().openMain(player);
    }

    private void openMain(Player player) {

        var config = CustomArmor.getInstance().getConfig();

        int size = config.getInt("gui.size", 54);
        size = Math.max(36, Math.min(54, size));
        size = ((size + 8) / 9) * 9;

        Inventory gui = Bukkit.createInventory(
                null, size, mainTitle()
        );

        gui.setItem(10, createItem(
                Material.DIAMOND_CHESTPLATE,
                "&bCustom Armor Sets",
                "&7Browse custom armor sets"
        ));

        gui.setItem(12, createItem(
                Material.NETHER_STAR,
                "&dArmor Abilities",
                "&7View special abilities"
        ));

        gui.setItem(14, createItem(
                Material.POTION,
                "&aArmor Effects",
                "&7View configured armor effects"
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
                "&eDuration: "
                        + config.getInt("preview.duration", 10)
                        + " seconds",
                "&cNo armor powers"
        ));

        gui.setItem(32, createItem(
                Material.BOOK,
                "&eInformation",
                "&7AimVortex CustomArmor",
                "&7Custom White Armor Set"
        ));

        fill(gui);
        player.openInventory(gui);
    }

    private void openSets(Player player) {

        Inventory gui = Bukkit.createInventory(
                null, 27, setsTitle()
        );

        boolean enabled = CustomArmor.getInstance()
                .getConfig()
                .getBoolean("armor.white.enabled", true);

        gui.setItem(13, createItem(
                enabled
                        ? Material.LEATHER_CHESTPLATE
                        : Material.BARRIER,
                enabled
                        ? "&f&lWhite Armor Set"
                        : "&cWhite Armor Disabled",
                "&7White dyed leather armor",
                "&7Configured enchantments and powers",
                enabled
                        ? "&eClick to preview"
                        : "&cCurrently disabled"
        ));

        gui.setItem(22, createItem(
                Material.ARROW, "&cBack"
        ));

        fill(gui);
        player.openInventory(gui);
    }

    private void openUpgrades(Player player) {

        var config = CustomArmor.getInstance().getConfig();

        Inventory gui = Bukkit.createInventory(
                null, 27, upgradesTitle()
        );

        ItemStack held =
                player.getInventory().getItemInMainHand();

        int level = ArmorUpgradeManager.getLevel(held);

        int maxLevel = Math.max(
                1,
                config.getInt("upgrades.max_level", 5)
        );

        if (!config.getBoolean("upgrades.enabled", true)) {

            gui.setItem(13, createItem(
                    Material.BARRIER,
                    "&cUpgrades Disabled"
            ));

        } else if (ArmorUpgradeManager.isCustomArmor(held)) {

            if (level >= maxLevel) {

                gui.setItem(13, createItem(
                        Material.NETHER_STAR,
                        "&6Maximum Upgrade Reached",
                        "&7Current Level: &f"
                                + level + "/" + maxLevel
                ));

            } else {

                int nextLevel = level + 1;
                int cost =
                        ArmorUpgradeManager.getCost(nextLevel);

                gui.setItem(13, createItem(
                        Material.DIAMOND,
                        "&b&lUpgrade Armor",
                        "&7Current Level: &f"
                                + level + "/" + maxLevel,
                        "&7Next Level: &a"
                                + nextLevel + "/" + maxLevel,
                        "&7Required Diamonds: &b" + cost,
                        "&eClick to upgrade held armor"
                ));
            }

        } else {

            gui.setItem(13, createItem(
                    Material.BARRIER,
                    "&cNo Custom Armor Held",
                    "&7Hold a CustomArmor piece",
                    "&7in your main hand first"
            ));
        }

        gui.setItem(22, createItem(
                Material.ARROW,
                "&cBack",
                "&7Return to main menu"
        ));

        fill(gui);
        player.openInventory(gui);
    }

    private void openConfiguredEffects(
            Player player,
            String title,
            String path
    ) {

        Inventory gui = Bukkit.createInventory(
                null, 27, title
        );

        ConfigurationSection section =
                CustomArmor.getInstance().getConfig()
                        .getConfigurationSection(
                                path + ".effects"
                        );

        int slot = 10;

        if (section != null) {

            for (String key : section.getKeys(false)) {

                if (slot > 16) {
                    break;
                }

                int amplifier = section.getInt(
                        key + ".amplifier", 0
                );

                gui.setItem(slot++, createItem(
                        Material.POTION,
                        "&a" + key.replace('_', ' '),
                        "&7Amplifier: &f" + amplifier,
                        "&7Provided by White Armor"
                ));
            }
        }

        if (slot == 10) {

            gui.setItem(13, createItem(
                    Material.BARRIER,
                    "&cNo Effects Configured"
            ));
        }

        gui.setItem(22, createItem(
                Material.ARROW, "&cBack"
        ));

        fill(gui);
        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        if (ArmorTrimGUI.handleClick(event)) {
            return;
        }

        String title = event.getView().getTitle();

        if (!title.equals(mainTitle())
                && !title.equals(setsTitle())
                && !title.equals(abilitiesTitle())
                && !title.equals(effectsTitle())
                && !title.equals(upgradesTitle())) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot < 0 || slot >= event.getView()
                .getTopInventory().getSize()) {
            return;
        }

        if (title.equals(setsTitle())) {

            if (slot == 13) {

                if (!CustomArmor.getInstance().getConfig()
                        .getBoolean("armor.white.enabled", true)) {
                    player.sendMessage(
                            color("&cWhite Armor is disabled!")
                    );
                    return;
                }

                player.closeInventory();

                CustomArmor.getInstance()
                        .getPreviewManager()
                        .startPreview(player);

            } else if (slot == 22) {

                openMain(player);
            }

            return;
        }

        if (title.equals(upgradesTitle())) {

            if (slot == 13) {

                ArmorUpgradeManager.upgrade(player);
                openUpgrades(player);

            } else if (slot == 22) {

                openMain(player);
            }

            return;
        }

        if (title.equals(abilitiesTitle())
                || title.equals(effectsTitle())) {

            if (slot == 22) {
                openMain(player);
            }

            return;
        }

        switch (slot) {

            case 10 -> openSets(player);

            case 12 -> openConfiguredEffects(
                    player,
                    abilitiesTitle(),
                    "armor.white.abilities"
            );

            case 14 -> openConfiguredEffects(
                    player,
                    effectsTitle(),
                    "armor.white.powers"
            );

            case 16 -> openUpgrades(player);

            case 30 -> ArmorTrimGUI.open(player);

            case 31 -> {

                player.closeInventory();

                CustomArmor.getInstance()
                        .getPreviewManager()
                        .startPreview(player);
            }

            case 32 -> player.sendMessage(
                    color("&eAimVortex CustomArmor")
            );
        }
    }

    private static void fill(Inventory gui) {

        ItemStack filler = createItem(
                Material.PURPLE_STAINED_GLASS_PANE,
                "&5 "
        );

        for (int i = 0; i < gui.getSize(); i++) {

            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
    }

    private static ItemStack createItem(
            Material material,
            String name,
            String... lore
    ) {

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
