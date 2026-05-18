package com.meteor.shower.event;

import com.meteor.shower.block.AstraliteBlock;
import com.meteor.shower.effect.WitherZoneEffect;
import com.mojang.datafixers.util.Pair;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.FallingBlock;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class FallingMeteorTask implements Runnable {
    
    private final MeteorShowerPlugin plugin;
    private final Location targetLocation;
    private final int craterRadius;
    private final boolean isGiant;
    
    private FallingBlock fallingBlock;
    private BukkitTask task;
    private boolean active;
    private Vector velocity;
    private double damageRadius;
    private List<Pair<Location, Material>> protectedBlocks;
    
    private static final double GRAVITY = 0.15;
    private static final double TERMINAL_VELOCITY = 1.5;
    private static final double METEOR_SPEED = 0.8;
    
    public FallingMeteorTask(MeteorShowerPlugin plugin, Location targetLocation, int craterRadius, boolean isGiant) {
        this.plugin = plugin;
        this.targetLocation = targetLocation.clone();
        this.craterRadius = craterRadius;
        this.isGiant = isGiant;
        this.active = true;
        this.protectedBlocks = new ArrayList<>();
        this.damageRadius = craterRadius * 1.5;
    }
    
    public void start() {
        // Spawn the falling block 100 blocks above target
        Location spawnLocation = targetLocation.clone();
        spawnLocation.setY(spawnLocation.getY() + 100);
        
        Material meteorMaterial = isGiant ? Material.BLACK_CONCRETE : Material.COBBLESTONE;
        fallingBlock = spawnLocation.getWorld().spawnFallingBlock(spawnLocation, meteorMaterial.createBlockData());
        fallingBlock.setDropItem(false);
        fallingBlock.setGlowing(true);
        fallingBlock.setVelocity(new Vector(0, -METEOR_SPEED, 0));
        
        // Schedule collision check
        task = Bukkit.getScheduler().runTaskTimer(plugin, this, 1L, 1L);
    }
    
    @Override
    public void run() {
        if (!active || fallingBlock == null || fallingBlock.isDead()) {
            onImpact();
            return;
        }
        
        Location loc = fallingBlock.getLocation();
        
        // Check if hit ground or close enough to target
        if (loc.getY() <= targetLocation.getY() + 5) {
            onImpact();
            return;
        }
        
        // Check for players in damage zone and apply damage
        applyAirDamage(loc);
    }
    
    private void applyAirDamage(Location loc) {
        double radius = damageRadius;
        loc.getWorld().getPlayers().forEach(player -> {
            if (player.getLocation().distance(loc) < radius) {
                double damage = isGiant ? 12.0 : 6.0;
                player.damage(damage);
            }
        });
    }
    
    private void onImpact() {
        active = false;
        if (task != null) {
            task.cancel();
        }
        
        if (fallingBlock != null && !fallingBlock.isDead()) {
            fallingBlock.remove();
        }
        
        Location impactLoc = targetLocation.clone();
        impactLoc.setY(impactLoc.getWorld().getHighestBlockYAt(impactLoc.getBlockX(), impactLoc.getBlockZ()));
        
        // Generate crater
        CraterGenerator.generateCrater(impactLoc, craterRadius);
        
        // Spawn Astralite block at center
        AstraliteBlock.spawnAstralite(impactLoc);
        
        // Spawn Wither zone if this is a giant meteor
        if (isGiant) {
            WitherZoneEffect.spawnWitherZone(impactLoc, 7); // Larger radius for giant
        }
        
        // Apply impact damage
        applyImpactDamage(impactLoc);
        
        // Spawn mini-boss for giant meteor
        if (isGiant) {
            spawnMiniBoss(impactLoc);
        }
        
        plugin.getLogger().info("Meteor impacted at " + impactLoc + " with crater radius " + craterRadius);
    }
    
    private void applyImpactDamage(Location loc) {
        double radius = craterRadius * 2.0;
        loc.getWorld().getPlayers().forEach(player -> {
            if (player.getLocation().distance(loc) < radius) {
                double damage = isGiant ? 16.0 : 8.0;
                player.damage(damage);
            }
        });
    }
    
    private void spawnMiniBoss(Location loc) {
        // This will delegate to entity module for Wither Boss creation
        // Simple placeholder - actual implementation should use WitherBoss class
        plugin.getServer().broadcastMessage("§c⚠ A §4Giant Meteor §chas struck! A powerful guardian has awakened!");
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void cancel() {
        active = false;
        if (task != null) {
            task.cancel();
        }
        if (fallingBlock != null && !fallingBlock.isDead()) {
            fallingBlock.remove();
        }
    }
}