package me.swaggefg.meteorshower.event.impl;

import me.swaggefg.meteorshower.event.BaseEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class RelicHuntEvent extends BaseEvent {

    public RelicHuntEvent(JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected void onStart() {
        plugin.getLogger().info("Relic Hunt event started!");
        // TODO: Implement relic hunt logic
    }

    @Override
    protected void onStop() {
        plugin.getLogger().info("Relic Hunt event stopped!");
        // TODO: Cleanup relic hunt
    }

    @Override
    public String getName() {
        return "RelicHunt";
    }
}
