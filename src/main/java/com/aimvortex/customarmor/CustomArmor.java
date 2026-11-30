
package com.aimvortex.customarmor;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class CustomArmor extends JavaPlugin {

    private static CustomArmor instance;
    private NamespacedKey armorKey;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        armorKey = new NamespacedKey(this, "custom_armor");

        getLogger().info("AimVortex CustomArmor Enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AimVortex CustomArmor Disabled!");
    }

    public static CustomArmor getInstance() {
        return instance;
    }

    public NamespacedKey getArmorKey() {
        return armorKey;
    }
}
