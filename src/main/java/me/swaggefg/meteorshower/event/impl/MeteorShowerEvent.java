package me.swaggefg.meteorshower.event.impl;

import me.swaggefg.meteorshower.event.BaseEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class MeteorShowerEvent extends BaseEvent {

    public MeteorShowerEvent(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected void onStart() {
        plugin.getLogger().info("Meteor Shower event started!");
        // TODO: Implement meteor shower logic
    }

    @Override
    protected void onStop() {
        plugin.getLogger().info("Meteor Shower event stopped!");
        // TODO: Cleanup meteor shower
    }

    @Override
    public String getName() {
        return "MeteorShower";
    }
}
