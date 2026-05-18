package com.meteor.shower.event;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

public class MeteorShowerEvent {
    
    private final MeteorShowerManager manager;
    private final Location center;
    private final int totalMeteors;
    private final int eventDuration;
    private final boolean giantMeteorFinale;
    
    private int meteorsSpawned;
    private int ticksElapsed;
    private boolean active;
    private List<FallingMeteorTask> activeMeteors;
    
    public MeteorShowerEvent(MeteorShowerManager manager, Location center, int totalMeteors, 
                            int eventDuration, boolean giantMeteorFinale) {
        this.manager = manager;
        this.center = center;
        this.totalMeteors = totalMeteors;
        this.eventDuration = eventDuration;
        this.giantMeteorFinale = giantMeteorFinale;
        this.meteorsSpawned = 0;
        this.ticksElapsed = 0;
        this.active = true;
        this.activeMeteors = new ArrayList<>();
    }
    
    public void tick() {
        if (!active) return;
        
        ticksElapsed++;
        
        // Spawn meteors at intervals
        if (meteorsSpawned < totalMeteors) {
            int interval = manager.getMeteorInterval();
            if (ticksElapsed % interval == 0) {
                boolean isGiant = false;
                // Last meteor is giant if finale enabled and it's the final meteor
                if (giantMeteorFinale && meteorsSpawned == totalMeteors - 1) {
                    isGiant = true;
                }
                
                Location meteorLoc = manager.getRandomSurfaceLocation(
                    center.getWorld(),
                    center.getBlockX() - 50, center.getBlockX() + 50,
                    center.getBlockZ() - 50, center.getBlockZ() + 50
                );
                
                manager.spawnMeteor(meteorLoc, isGiant);
                meteorsSpawned++;
            }
        }
        
        // Check if event should end
        if (ticksElapsed >= eventDuration && activeMeteors.isEmpty()) {
            active = false;
        }
        
        // Clean up finished meteors
        activeMeteors.removeIf(meteor -> !meteor.isActive());
    }
    
    public void registerMeteor(FallingMeteorTask meteor) {
        activeMeteors.add(meteor);
    }
    
    public void stop() {
        active = false;
        for (FallingMeteorTask meteor : activeMeteors) {
            meteor.cancel();
        }
        activeMeteors.clear();
    }
    
    public boolean isActive() {
        return active;
    }
    
    public Location getCenter() {
        return center;
    }
    
    public int getMeteorsSpawned() {
        return meteorsSpawned;
    }
    
    public int getTotalMeteors() {
        return totalMeteors;
    }
}