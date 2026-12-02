package me.swaggefg.meteorshower;

import lombok.Getter;
import me.swaggefg.meteorshower.manager.EventManager;
import org.bukkit.plugin.java.JavaPlugin;

public class MeteorShower extends JavaPlugin {

    @Getter
    private static MeteorShower instance;

    @Getter
    private EventManager eventManager;

    @Override
    public void onEnable() {
        instance = this;
        
        this.eventManager = new EventManager(this);
        
        getLogger().info("MeteorShower has been enabled!");
    }

    @Override
    public void onDisable() {
        if (eventManager != null) {
            eventManager.stopActiveEvent();
        }
        getLogger().info("MeteorShower has been disabled!");
    }
}
