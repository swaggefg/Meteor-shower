package com.meteor.shower;

import com.meteor.shower.event.MeteorShowerManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public class MeteorShowerCommand implements CommandExecutor {

    private final MeteorShowerPlugin plugin;

    public MeteorShowerCommand(MeteorShowerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "start" -> {
                if (!sender.hasPermission("meteorshower.admin")) {
                    sender.sendMessage("§cYou don't have permission to use this command.");
                    return true;
                }
                Player target = sender instanceof Player ? (Player) sender : null;
                if (args.length > 1) {
                    target = plugin.getServer().getPlayer(args[1]);
                }
                if (target == null) {
                    sender.sendMessage("§cPlayer not found or console must specify a player.");
                    return true;
                }
                plugin.getEventManager().startEvent(target.getLocation());
                sender.sendMessage("§aMeteor Shower event started at " + target.getLocation());
            }
            case "stop" -> {
                if (!sender.hasPermission("meteorshower.admin")) {
                    sender.sendMessage("§cYou don't have permission to use this command.");
                    return true;
                }
                plugin.getEventManager().stopEvent();
                sender.sendMessage("§aMeteor Shower event stopped.");
            }
            case "status" -> {
                boolean active = plugin.getEventManager().isEventActive();
                if (active) {
                    sender.sendMessage("§aMeteor Shower event is currently active!");
                } else {
                    sender.sendMessage("§cNo Meteor Shower event is currently active.");
                }
            }
            case "reload" -> {
                if (!sender.hasPermission("meteorshower.admin")) {
                    sender.sendMessage("§cYou don't have permission to use this command.");
                    return true;
                }
                plugin.reloadConfig();
                sender.sendMessage("§aConfiguration reloaded.");
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6=== Meteor Shower Commands ===");
        sender.sendMessage("§e/meteorshower start [player] §7- Start meteor shower event");
        sender.sendMessage("§e/meteorshower stop §7- Stop the current event");
        sender.sendMessage("§e/meteorshower status §7- Check event status");
        sender.sendMessage("§e/meteorshower reload §7- Reload configuration");
    }
}