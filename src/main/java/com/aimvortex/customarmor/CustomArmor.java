
package com.aimvortex.customarmor;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class CustomArmor extends JavaPlugin {

    private static CustomArmor instance;

    private NamespacedKey armorKey;
    private PreviewManager previewManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        armorKey = new NamespacedKey(this, "custom_armor");

        previewManager = new PreviewManager(this);

        getServer().getPluginManager().registerEvents(
                previewManager, this
        );

        getServer().getPluginManager().registerEvents(
                new ArmorGUI(), this
        );

        if (getCommand("customarmor") == null) {
            getLogger().severe(
                    "Command customarmor is missing from plugin.yml!"
            );
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        ArmorCommand armorCommand = new ArmorCommand();

        getCommand("customarmor").setExecutor(armorCommand);
        getCommand("customarmor").setTabCompleter(armorCommand);

        validateUpgradeConfig();

        getServer().getScheduler().runTaskTimer(
                this,
                ArmorPowerManager::checkAllPlayers,
                20L,
                40L
        );

        getLogger().info("AimVortex CustomArmor Enabled!");
    }

    private void validateUpgradeConfig() {

        if (getConfig().getInt("upgrades.max_level", 5) < 1) {
            getConfig().set("upgrades.max_level", 5);
        }

        if (getConfig().getInt(
                "upgrades.base_diamond_cost", 2) < 1) {
            getConfig().set("upgrades.base_diamond_cost", 2);
        }

        if (getConfig().getInt(
                "upgrades.protection_bonus_per_level", 2) < 0) {
            getConfig().set(
                    "upgrades.protection_bonus_per_level", 2
            );
        }

        saveConfig();
    }

    @Override
    public void onDisable() {

        if (previewManager != null) {
            previewManager.stopAll();
        }

        getLogger().info("AimVortex CustomArmor Disabled!");
    }

    public static CustomArmor getInstance() {
        return instance;
    }

    public NamespacedKey getArmorKey() {
        return armorKey;
    }

    public PreviewManager getPreviewManager() {
        return previewManager;
    }
}
