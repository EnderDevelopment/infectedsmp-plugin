package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;

public final class InfectionListener implements Listener {

    private final InfectedManager manager;
    private final CureItem cureItem;

    public InfectionListener(InfectedManager manager, CureItem cureItem) {
        this.manager = manager;
        this.cureItem = cureItem;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        manager.applyVisuals(event.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTask(manager.getPlugin(), () -> manager.applyVisuals(player));
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (item.getType() == Material.MILK_BUCKET) {
            // Milk clears potion effects; re-assert the visuals right after.
            Player player = event.getPlayer();
            Bukkit.getScheduler().runTask(manager.getPlugin(), () -> manager.applyVisuals(player));
            return;
        }
        if (cureItem.isCureItem(item)) {
            Player player = event.getPlayer();
            if (manager.isInfected(player)) {
                manager.setInfected(player, false);
                Bukkit.broadcast(Component.text(player.getName() + " has been cured of the infection!")
                        .color(NamedTextColor.GREEN));
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        Player killer = victim.getKiller();

        // Head drop for infected players.
        if (manager.isInfected(victim)) {
            ItemStack head = createHead(victim);
            List<ItemStack> drops = event.getDrops();
            drops.add(head);
        }

        if (killer == null || killer.equals(victim)) {
            return;
        }

        if (manager.isInfected(killer)) {
            // An infected killer infects the victim.
            manager.setInfected(victim, true);
            Bukkit.broadcast(Component.text(killer.getName() + " infected " + victim.getName() + "!")
                    .color(NamedTextColor.RED));
        } else if (manager.isInfected(victim)) {
            // A normal (healthy) player kill cures the infected victim.
            manager.setInfected(victim, false);
            Bukkit.broadcast(Component.text(victim.getName() + " was cured by " + killer.getName() + "'s kill!")
                    .color(NamedTextColor.GREEN));
        }
    }

    private ItemStack createHead(Player victim) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(victim);
        meta.displayName(Component.text(victim.getName() + "'s Infected Head").color(NamedTextColor.DARK_GREEN));
        head.setItemMeta(meta);
        return head;
    }
}
