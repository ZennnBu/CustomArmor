
package com.aimvortex.customarmor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ArmorCommand implements CommandExecutor {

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
                sender.sendMessage(ChatColor.RED + "Player not found!");
                return true;
            }

            if (!args[2].equalsIgnoreCase("white")) {
                sender.sendMessage(ChatColor.RED + "Unknown armor set!");
                return true;
            }

            ItemStack[] armor = ArmorManager.getFullSet("white");

            if (armor.length == 0) {
                sender.sendMessage(ChatColor.RED + "Armor set unavailable!");
                return true;
            }

            for (ItemStack item : armor) {
                target.getInventory().addItem(item).values()
                        .forEach(leftover ->
                                target.getWorld().dropItemNaturally(
                                        target.getLocation(), leftover
                                ));
            }

            sender.sendMessage(ChatColor.GREEN
                    + "White Armor given to " + target.getName() + "!");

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

        sender.sendMessage(ChatColor.YELLOW
                + "Commands: /customarmor | /customarmor give <player> white | /customarmor reload");

        return true;
    }
}
