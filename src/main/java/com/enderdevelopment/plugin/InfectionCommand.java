package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class InfectionCommand {

    private final InfectedManager manager;
    private final CureItem cureItem;

    public InfectionCommand(InfectedManager manager, CureItem cureItem) {
        this.manager = manager;
        this.cureItem = cureItem;
    }

    public boolean handle(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "start" -> {
                Set<UUID> ids = manager.getInfectedIds();
                List<String> names = new ArrayList<>();
                for (UUID id : ids) {
                    Player p = Bukkit.getPlayer(id);
                    if (p != null) {
                        names.add(p.getName());
                        manager.setInfected(p, true);
                    }
                }
                Bukkit.broadcast(Component.text("The infection has started! " + names.size()
                        + " patient(s) zero: " + String.join(", ", names)).color(NamedTextColor.DARK_RED));
            }
            case "infect" -> {
                Player target = requirePlayer(sender, args);
                if (target == null) return true;
                manager.setInfected(target, true);
                sender.sendMessage(Component.text(target.getName() + " is now infected.").color(NamedTextColor.RED));
                target.sendMessage(Component.text("You have been infected!").color(NamedTextColor.DARK_RED));
            }
            case "cure" -> {
                Player target = requirePlayer(sender, args);
                if (target == null) return true;
                manager.setInfected(target, false);
                sender.sendMessage(Component.text(target.getName() + " has been cured.").color(NamedTextColor.GREEN));
                target.sendMessage(Component.text("You have been cured!").color(NamedTextColor.GREEN));
            }
            case "list" -> {
                List<String> names = new ArrayList<>();
                for (UUID id : manager.getInfectedIds()) {
                    Player p = Bukkit.getPlayer(id);
                    names.add(p != null ? p.getName() : id.toString());
                }
                if (names.isEmpty()) {
                    sender.sendMessage(Component.text("No players are infected.").color(NamedTextColor.YELLOW));
                } else {
                    sender.sendMessage(Component.text("Infected players: " + String.join(", ", names))
                            .color(NamedTextColor.GREEN));
                }
            }
            case "give" -> {
                Player target = requirePlayer(sender, args);
                if (target == null) return true;
                target.getInventory().addItem(cureItem.create());
                sender.sendMessage(Component.text("Gave a Cure to " + target.getName() + ".").color(NamedTextColor.GREEN));
                target.sendMessage(Component.text("You received a Cure!").color(NamedTextColor.GREEN));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private Player requirePlayer(CommandSender sender, String[] args) {
        if (args.length >= 2) {
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(Component.text("Player not found: " + args[1]).color(NamedTextColor.RED));
            }
            return target;
        }
        if (sender instanceof Player self) {
            return self;
        }
        sender.sendMessage(Component.text("You must specify a player.").color(NamedTextColor.RED));
        return null;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("InfectedSMP commands:").color(NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/infection start - Begin the outbreak").color(NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/infection infect [player] - Infect a player").color(NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/infection cure [player] - Cure a player").color(NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/infection list - List infected players").color(NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/infection give [player] - Give a Cure item").color(NamedTextColor.YELLOW));
    }
}
