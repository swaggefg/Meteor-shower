package me.swaggefg.meteorshower.manager;

import lombok.Getter;
import me.swaggefg.meteorshower.event.BaseEvent;
import me.swaggefg.meteorshower.event.impl.MeteorShowerEvent;
import me.swaggefg.meteorshower.event.impl.RelicHuntEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class EventManager {

    private final JavaPlugin plugin;
    private final Map<String, BaseEvent> registeredEvents = new HashMap<>();
    
    @Getter
    private BaseEvent activeEvent;

    public EventManager(JavaPlugin plugin) {
        this.plugin = plugin;
        registerDefaultEvents();
    }

    private void registerDefaultEvents() {
        registerEvent(new MeteorShowerEvent(plugin));
        registerEvent(new RelicHuntEvent(plugin));
    }

    public void registerEvent(BaseEvent event) {
        registeredEvents.put(event.getName().toLowerCase(), event);
    }

    public void startEvent(String name) {
        if (activeEvent != null) {
            stopActiveEvent();
        }
        
        Optional.ofNullable(registeredEvents.get(name.toLowerCase()))
                .ifPresent(event -> {
                    activeEvent = event;
                    event.start();
                });
    }

    public void stopActiveEvent() {
        if (activeEvent != null) {
            activeEvent.stop();
            activeEvent = null;
        }
    }
}
