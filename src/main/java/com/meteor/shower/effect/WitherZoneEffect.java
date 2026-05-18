package com.meteor.shower.effect;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WitherZoneEffect {
    
    private static final Map<Location, WitherZoneData> activeZones = new HashMap<>();
    
    public static void spawnWitherZone(Location center, int radius) {
        WitherZoneData data = new WitherZoneData(center, radius);
        activeZones.put(center, data);
        data.start();
    }
    
    public static void removeWitherZone(Location center) {
        WitherZoneData data = activeZones.remove(center);
        if (data != null) {
            data.stop();
        }
    }
    
    public static Map<Location, WitherZoneData> getActiveZones() {
        return new HashMap<>(activeZones);
    }
    
    public static class WitherZoneData {
        private final Location center;
        private final int baseRadius;
        private BukkitTask task;
        private boolean active;
        private int currentRadius;
        private long startTime;
        
        public WitherZoneData(Location center, int baseRadius) {
            this.center = center;
            this.baseRadius = baseRadius;
            this.currentRadius = baseRadius;
            this.active = true;
            this.startTime = System.currentTimeMillis();
        }
        
        public void start() {
            task = Bukkit.getScheduler().runTaskTimer(
                com.meteor.shower.MeteorShowerPlugin.getInstance(),
                this::applyEffects,
                0L, 5L // Apply effects every 5 ticks (0.25 seconds)
            );
        }
        
        public void stop() {
            active = false;
            if (task != null) {
                task.cancel();
            }
        }
        
        private void applyEffects() {
            if (!active) return;
            
            // Gradually increase radius over time (scale with distance)
            long elapsed = System.currentTimeMillis() - startTime;
            currentRadius = baseRadius + (int)(elapsed / 10000); // +1 radius per 10 seconds
            
            center.getWorld().getPlayers().forEach(player -> {
                double distance = player.getLocation().distance(center);
                
                // Calculate effect intensity based on distance from center
                double proximityRatio = 1.0 - (distance / currentRadius);
                if (proximityRatio < 0) return;
                
                // Apply WITHER effect - intensity scales with proximity
                int witherAmplifier = (int)(proximityRatio * 2);
                int witherDuration = 40; // 2 seconds
                player.addPotionEffect(new PotionEffect(
                    PotionEffectType.WITHER,
                    witherDuration,
                    Math.max(0, Math.min(2, witherAmplifier)),
                    false,
                    true
                ));
                
                // Apply BLINDNESS at outer edges
                if (proximityRatio > 0.7) {
                    player.addPotionEffect(new PotionEffect(
                        PotionEffectType.BLINDNESS,
                        30,
                        0,
                        false,
                        false
                    ));
                }
                
                // Apply SLOW at close range
                if (proximityRatio > 0.4) {
                    player.addPotionEffect(new PotionEffect(
                        PotionEffectType.SLOW,
                        20,
                        0,
                        false,
                        true
                    ));
                }
            });
        }
        
        public Location getCenter() {
            return center;
        }
        
        public int getCurrentRadius() {
            return currentRadius;
        }
        
        public boolean isActive() {
            return active;
        }
    }
}