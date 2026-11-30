
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class PreviewManager implements Listener {

    private final CustomArmor plugin;

    private final Map<UUID, ItemStack[]> savedArmor =
            new HashMap<>();

    private final Map<UUID, BukkitTask> previewTasks =
            new HashMap<>();

    private final Map<UUID, ItemStack[]> pendingRestore =
            new HashMap<>();

    public PreviewManager(CustomArmor plugin) {
        this.plugin = plugin;
    }

    public boolean isPreviewing(Player player) {
        return previewTasks.containsKey(player.getUniqueId());
    }

    public boolean startPreview(Player player) {

        UUID uuid = player.getUniqueId();

        if (isPreviewing(player)) {
            player.sendMessage(
                    ChatColor.RED + "Preview already active!"
            );
            return false;
        }

        if (!plugin.getConfig().getBoolean(
                "armor.white.enabled", true)) {
            player.sendMessage(
                    ChatColor.RED + "White Armor is disabled!"
            );
            return false;
        }

        int duration = Math.max(
                1,
                plugin.getConfig().getInt(
                        "preview.duration", 10
                )
        );

        PlayerInventory inventory = player.getInventory();

        savedArmor.put(
                uuid,
                inventory.getArmorContents().clone()
        );

        ItemStack[] preview = {
                createPreview(Material.LEATHER_BOOTS),
                createPreview(Material.LEATHER_LEGGINGS),
                createPreview(Material.LEATHER_CHESTPLATE),
                createPreview(Material.LEATHER_HELMET)
        };

        inventory.setArmorContents(preview);

        player.sendMessage(
                ChatColor.GREEN
                        + "White Armor Preview started for "
                        + duration + " seconds!"
        );

        BukkitTask task = Bukkit.getScheduler().runTaskLater(
                plugin,
                () -> stopPreview(player),
                duration * 20L
        );

        previewTasks.put(uuid, task);

        return true;
    }

    private ItemStack createPreview(Material material) {

        ItemStack item = new ItemStack(material);

        if (!(item.getItemMeta()
                instanceof LeatherArmorMeta meta)) {
            return item;
        }

        ConfigurationSection config =
                plugin.getConfig().getConfigurationSection(
                        "armor.white"
                );

        meta.setColor(Color.WHITE);

        String piece = switch (material) {
            case LEATHER_HELMET -> "helmet";
            case LEATHER_CHESTPLATE -> "chestplate";
            case LEATHER_LEGGINGS -> "leggings";
            case LEATHER_BOOTS -> "boots";
            default -> "armor";
        };

        String name = config == null
                ? "&fWhite Armor"
                : config.getString(
                        "pieces." + piece + ".name",
                        "&fWhite Armor"
                );

        meta.setDisplayName(
                ChatColor.translateAlternateColorCodes(
                        '&', name
                )
        );

        item.setItemMeta(meta);

        if (config != null
                && config.getBoolean("trim.enabled", true)
                && item.getItemMeta() instanceof ArmorMeta armorMeta) {

            try {
                String materialName = config.getString(
                        "trim.material", "QUARTZ"
                );

                String patternName = config.getString(
                        "trim.pattern", "SENTRY"
                );

                TrimMaterial trimMaterial =
                        Registry.TRIM_MATERIAL.get(
                                NamespacedKey.minecraft(
                                        materialName.toLowerCase(
                                                Locale.ROOT
                                        )
                                )
                        );

                TrimPattern trimPattern =
                        Registry.TRIM_PATTERN.get(
                                NamespacedKey.minecraft(
                                        patternName.toLowerCase(
                                                Locale.ROOT
                                        )
                                )
                        );

                if (trimMaterial != null
                        && trimPattern != null) {

                    armorMeta.setTrim(
                            new ArmorTrim(
                                    trimMaterial,
                                    trimPattern
                            )
                    );

                    item.setItemMeta(armorMeta);
                }

            } catch (Exception exception) {
                plugin.getLogger().warning(
                        "Could not apply preview trim: "
                                + exception.getMessage()
                );
            }
        }

        return item;
    }

    public void stopPreview(Player player) {

        UUID uuid = player.getUniqueId();

        ItemStack[] original = savedArmor.remove(uuid);

        BukkitTask task = previewTasks.remove(uuid);

        if (task != null && !task.isCancelled()) {
            task.cancel();
        }

        if (original == null) {
            return;
        }

        player.getInventory().setArmorContents(original);

        player.sendMessage(
                ChatColor.YELLOW
                        + "Preview ended! Original armor restored."
        );
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        if (event.getWhoClicked() instanceof Player player
                && isPreviewing(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {

        if (event.getWhoClicked() instanceof Player player
                && isPreviewing(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {

        if (isPreviewing(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {

        if (isPreviewing(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {

        Player player = event.getEntity();
        UUID uuid = player.getUniqueId();

        if (!isPreviewing(player)) {
            return;
        }

        BukkitTask task = previewTasks.remove(uuid);

        if (task != null && !task.isCancelled()) {
            task.cancel();
        }

        ItemStack[] original = savedArmor.remove(uuid);

        if (original != null) {
            pendingRestore.put(uuid, original);
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {

        UUID uuid = event.getPlayer().getUniqueId();

        ItemStack[] original = pendingRestore.remove(uuid);

        if (original == null) {
            return;
        }

        Bukkit.getScheduler().runTask(
                plugin,
                () -> event.getPlayer().getInventory()
                        .setArmorContents(original)
        );
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {

        UUID uuid = event.getPlayer().getUniqueId();

        stopPreview(event.getPlayer());
        pendingRestore.remove(uuid);
    }

    public void stopAll() {

        for (UUID uuid :
                savedArmor.keySet().toArray(new UUID[0])) {

            Player player = Bukkit.getPlayer(uuid);

            if (player != null) {
                stopPreview(player);
            }
        }
    }
}
