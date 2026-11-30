
package com.aimvortex.customarmor;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ArmorCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length == 0) {
            ArmorGUI.open(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!player.hasPermission("customarmor.admin")) {
                player.sendMessage(ChatColor.RED + "No permission!");
                return true;
            }

            CustomArmor.getInstance().reloadConfig();
            player.sendMessage(ChatColor.GREEN + "CustomArmor config reloaded!");
            return true;
        }

        player.sendMessage(ChatColor.YELLOW + "Usage: /customarmor");
        return true;
    }
}
