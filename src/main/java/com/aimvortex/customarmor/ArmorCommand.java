
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArmorCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (args.length == 0) {

            if (!(sender instanceof Player player)) {
                sender.sendMessage("Players only!");
                return true;
            }

            ArmorGUI.open(player);
            return true;
        }

        if (!sender.isOp()) {
            sender.sendMessage(ChatColor.RED
                    + "Only operators can use this command!");
            return true;
        }

        if (args[0].equalsIgnoreCase("give")) {

            if (args.length < 3) {
                sender.sendMessage(ChatColor.YELLOW
                        + "Usage: /customarmor give <player> white");
                return true;
            }

            Player target = Bukkit.getPlayerExact(args[1]);

            if (target == null) {
                sender.sendMessage(ChatColor.RED
                        + "Player not found!");
                return true;
            }

            if (!args[2].equalsIgnoreCase("white")) {
                sender.sendMessage(ChatColor.RED
                        + "Unknown armor set!");
                return true;
            }

            if (!CustomArmor.getInstance().getConfig()
                    .getBoolean("armor.white.enabled", true)) {
                sender.sendMessage(ChatColor.RED
                        + "White Armor is disabled in config!");
                return true;
            }

            ItemStack[] armor =
                    ArmorManager.getFullSet("white");

            if (armor.length == 0) {
                sender.sendMessage(ChatColor.RED
                        + "Armor set unavailable!");
                return true;
            }

            for (ItemStack item : armor) {
                target.getInventory().addItem(item)
                        .values()
                        .forEach(leftover ->
                                target.getWorld().dropItemNaturally(
                                        target.getLocation(),
                                        leftover
                                )
                        );
            }

            sender.sendMessage(ChatColor.GREEN
                    + "White Armor given to "
                    + target.getName() + "!");

            target.sendMessage(ChatColor.GREEN
                    + "You received the White Custom Armor!");

            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {

            CustomArmor.getInstance().reloadConfig();

            sender.sendMessage(ChatColor.GREEN
                    + "CustomArmor config reloaded!");

            return true;
        }

        sender.sendMessage(ChatColor.GOLD
                + "AimVortex CustomArmor Commands:");

        sender.sendMessage(ChatColor.YELLOW
                + "/customarmor");

        sender.sendMessage(ChatColor.YELLOW
                + "/customarmor give <player> white");

        sender.sendMessage(ChatColor.YELLOW
                + "/customarmor reload");

        return true;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {

        List<String> suggestions = new ArrayList<>();

        if (!sender.isOp()) {
            return suggestions;
        }

        if (args.length == 1) {
            suggestions.add("give");
            suggestions.add("reload");

        } else if (args.length == 2
                && args[0].equalsIgnoreCase("give")) {

            for (Player player : Bukkit.getOnlinePlayers()) {
                suggestions.add(player.getName());
            }

        } else if (args.length == 3
                && args[0].equalsIgnoreCase("give")) {

            suggestions.add("white");
        }

        String current = args[args.length - 1];

        suggestions.removeIf(value ->
                !value.toLowerCase()
                        .startsWith(current.toLowerCase())
        );

        return suggestions;
    }
}
