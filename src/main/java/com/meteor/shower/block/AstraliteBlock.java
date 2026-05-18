package com.meteor.shower.block;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AstraliteBlock {
    
    public static final Material ASTRALITE_MATERIAL = Material.BEACON;
    private static final String ASTRALITE_NBT = "meteor_astralite";
    
    private static final Map<Location, AstraliteData> astraliteBlocks = new HashMap<>();
    
    public static void spawnAstralite(Location location) {
        Block block = location.getBlock();
        block.setType(ASTRALITE_MATERIAL);
        
        // Store data
        AstraliteData data = new AstraliteData(location, System.currentTimeMillis());
        astraliteBlocks.put(location, data);
        
        // Start wither effect around it
        WitherAuraTask.startAura(location);
        
        Bukkit.getLogger().info("Astralite block spawned at " + location);
    }
    
    public static boolean isAstralite(Location location) {
        Block block = location.getBlock();
        return block.getType() == ASTRALITE_MATERIAL && astraliteBlocks.containsKey(location);
    }
    
    public static void removeAstralite(Location location) {
        astraliteBlocks.remove(location);
        WitherAuraTask.stopAura(location);
    }
    
    public static Map<Location, AstraliteData> getAstraliteBlocks() {
        return new HashMap<>(astraliteBlocks);
    }
    
    public static class AstraliteData {
        private final Location location;
        private final long spawnTime;
        private int witherRadius;
        
        public AstraliteData(Location location, long spawnTime) {
            this.location = location;
            this.spawnTime = spawnTime;
            this.witherRadius = 5; // Initial radius
        }
        
        public Location getLocation() {
            return location;
        }
        
        public long getSpawnTime() {
            return spawnTime;
        }
        
        public int getWitherRadius() {
            return witherRadius;
        }
        
        public void increaseWitherRadius() {
            // Radius increases over time, up to max of 7
            long ageInSeconds = (System.currentTimeMillis() - spawnTime) / 1000;
            this.witherRadius = Math.min(7, 5 + (int)(ageInSeconds / 30)); // +1 radius per 30 seconds
        }
    }
    
    // Task that applies wither effect to players near Astralite blocks
    public static class WitherAuraTask {
        private static final Map<Location, BukkitTask> activeAuras = new HashMap<>();
        
        public static void startAura(Location location) {
            if (activeAuras.containsKey(location)) {
                return;
            }
            
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(
                com.meteor.shower.MeteorShowerPlugin.getInstance(),
                () -> applyWitherAura(location),
                0L, 10L // Check every 10 ticks (0.5 seconds)
            );
            activeAuras.put(location, task);
        }
        
        public static void stopAura(Location location) {
            BukkitTask task = activeAuras.remove(location);
            if (task != null) {
                task.cancel();
            }
        }
        
        private static void applyWitherAura(Location location) {
            AstraliteData data = astraliteBlocks.get(location);
            if (data == null) {
                stopAura(location);
                return;
            }
            
            data.increaseWitherRadius();
            int radius = data.getWitherRadius();
            
            location.getWorld().getPlayers().forEach(player -> {
                double distance = player.getLocation().distance(location);
                if (distance <= radius) {
                    // Scale wither effect with proximity
                    int amplifier = (int)((1.0 - (distance / radius)) * 2);
                    player.addPotionEffect(new PotionEffect(
                        PotionEffectType.WITHER,
                        30, // Duration in ticks
                        Math.max(0, amplifier), // Amplifier (0-2)
                        false, // Particles
                        true  // Icon
                    ));
                }
            });
        }
    }
}