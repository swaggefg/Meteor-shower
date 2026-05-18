package com.meteor.shower;

import com.meteor.shower.event.MeteorShowerEvent;
import com.meteor.shower.event.MeteorShowerManager;
import org.bukkit.plugin.java.JavaPlugin;

public class MeteorShowerPlugin extends JavaPlugin {

    private static MeteorShowerPlugin instance;
    private MeteorShowerManager eventManager;

    @Override
    public void onEnable() {
        instance = this;
        
        this.eventManager = new MeteorShowerManager(this);
        
        getServer().getPluginManager().registerEvents(eventManager, this);
        
        getCommand("meteorshower").setExecutor(new MeteorShowerCommand(this));
        getCommand("meteorshower").setTabCompleter(new MeteorShowerTabCompleter());
        
        getLogger().info("Meteor Shower plugin enabled!");
    }

    @Override
    public void onDisable() {
        if (eventManager != null) {
            eventManager.stopEvent();
        }
        getLogger().info("Meteor Shower plugin disabled!");
    }

    public static MeteorShowerPlugin getInstance() {
        return instance;
    }

    public MeteorShowerManager getEventManager() {
        return eventManager;
    }
}