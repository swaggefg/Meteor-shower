package me.swaggefg.meteorshower.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.java.JavaPlugin;

@RequiredArgsConstructor
public abstract class BaseEvent {

    @Getter
    protected final JavaPlugin plugin;
    
    @Getter
    protected boolean active = false;

    /**
     * Called when the event starts.
     */
    public final void start() {
        if (active) return;
        active = true;
        onStart();
    }

    /**
     * Called when the event stops.
     */
    public final void stop() {
        if (!active) return;
        active = false;
        onStop();
    }

    protected abstract void onStart();

    protected abstract void onStop();

    public abstract String getName();
}
