package com.meteor.shower.event;

import com.meteor.shower.MeteorShowerPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MeteorShowerManager {
    
    private final MeteorShowerPlugin plugin;
    private MeteorShowerEvent currentEvent;
    private BukkitTask eventTask;
    private boolean isEventActive;
    private final Random random;
    
    private int meteorCount;
    private int meteorInterval; // ticks between meteors
    private int eventDuration; // total event duration in ticks
    private boolean giantMeteorFinale;
    
    public MeteorShowerManager(MeteorShowerPlugin plugin) {
        this.plugin = plugin;
        this.random = new Random();
        this.isEventActive = false;
        loadConfig();
    }
    
    private void loadConfig() {
        plugin.saveDefaultConfig();
        meteorCount = plugin.getConfig().getInt("meteor-shower.meteor-count", 15);
        meteorInterval = plugin.getConfig().getInt("meteor-shower.interval", 100);
        eventDuration = plugin.getConfig().getInt("meteor-shower.duration", 12000); // 10 minutes
        giantMeteorFinale = plugin.getConfig().getBoolean("meteor-shower.giant-meteor-finale", true);
    }
    
    public void startEvent(Location center) {
        if (isEventActive) {
            return;
        }
        
        isEventActive = true;
        currentEvent = new MeteorShowerEvent(this, center, meteorCount, eventDuration, giantMeteorFinale);
        
        eventTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!currentEvent.isActive()) {
                stopEvent();
                return;
            }
            currentEvent.tick();
        }, 0L, 1L);
        
        plugin.getLogger().info("Meteor Shower event started at " + center);
    }
    
    public void stopEvent() {
        isEventActive = false;
        if (eventTask != null) {
            eventTask.cancel();
            eventTask = null;
        }
        if (currentEvent != null) {
            currentEvent.stop();
            currentEvent = null;
        }
    }
    
    public void spawnMeteor(Location location, boolean isGiant) {
        int craterRadius = isGiant ? 8 : (3 + random.nextInt(3)); // 3-5 or 8 for giant
        
        // Create falling block meteor
        FallingMeteorTask meteor = new FallingMeteorTask(plugin, location, craterRadius, isGiant);
        meteor.start();
    }
    
    public Location getRandomSurfaceLocation(World world, int minX, int maxX, int minZ, int maxZ) {
        int x = minX + random.nextInt(maxX - minX);
        int z = minZ + random.nextInt(maxZ - minZ);
        int y = world.getHighestBlockYAt(x, z) + 50; // Spawn 50 blocks above surface
        return new Location(world, x, y, z);
    }
    
    public boolean isEventActive() {
        return isEventActive;
    }
    
    public MeteorShowerEvent getCurrentEvent() {
        return currentEvent;
    }
    
    public int getMeteorInterval() {
        return meteorInterval;
    }
}