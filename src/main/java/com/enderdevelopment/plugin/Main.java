package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private InfectedManager infectedManager;
    private CureItem cureItem;
    private InfectionCommand infectionCommand;

    @Override
    public void onEnable() {
        infectedManager = new InfectedManager(this);
        cureItem = new CureItem(this);
        infectionCommand = new InfectionCommand(infectedManager, cureItem);

        infectedManager.load();
        cureItem.registerRecipe(this);
        Bukkit.getPluginManager().registerEvents(new InfectionListener(infectedManager, cureItem), this);
        infectedManager.applyAll();

        getLogger().info("InfectedSMP enabled.");
    }

    @Override
    public void onDisable() {
        if (infectedManager != null) {
            infectedManager.save();
        }
        getLogger().info("InfectedSMP disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return infectionCommand.handle(sender, command, label, args);
    }

    public InfectedManager getInfectedManager() {
        return infectedManager;
    }
}
