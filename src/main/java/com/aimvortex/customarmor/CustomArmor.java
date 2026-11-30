
package com.aimvortex.customarmor;

import org.bukkit.plugin.java.JavaPlugin;

public final class CustomArmor extends JavaPlugin {

    private static CustomArmor instance;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        getLogger().info("AimVortex CustomArmor Enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AimVortex CustomArmor Disabled!");
    }

    public static CustomArmor getInstance() {
        return instance;
    }
}
