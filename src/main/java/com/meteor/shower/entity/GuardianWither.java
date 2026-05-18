package com.meteor.shower.entity;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Wither;
import org.bukkit.entity.Skeleton;

public class GuardianWither {
    
    private final Wither wither;
    private boolean isAlive;
    
    public GuardianWither(Location location, int level) {
        this.wither = (Wither) location.getWorld().spawnEntity(location, EntityType.WITHER);
        this.isAlive = true;
        
        // Configure boss stats based on level
        configureWither();
        
        // Set custom name
        String bossName = switch(level) {
            case 1 -> "§4§lGuardian of the Crater";
            case 2 -> "§4§lAncient Wither Guardian";
            default -> "§4§lMeteor Wither Boss";
        };
        wither.setCustomName(bossName);
        wither.setCustomNameVisible(true);
    }
    
    private void configureWither() {
        // Set health
        double health = 300.0; // Boss-level health
        wither.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(health);
        wither.setHealth(health);
        
        // Set damage
        wither.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(15.0);
        
        // Set movement speed
        wither.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(0.25);
        
        // Invulnerability during spawn animation
        wither.setInvulnerable(true);
        Bukkit.getScheduler().runTaskLater(
            com.meteor.shower.MeteorShowerPlugin.getInstance(),
            () -> {
                if (wither != null && !wither.isDead()) {
                    wither.setInvulnerable(false);
                }
            },
            200L // 10 seconds
        );
    }
    
    public void despawn() {
        isAlive = false;
        if (wither != null && !wither.isDead()) {
            wither.remove();
        }
    }
    
    public Wither getWither() {
        return wither;
    }
    
    public boolean isAlive() {
        return isAlive && wither != null && !wither.isDead();
    }
}