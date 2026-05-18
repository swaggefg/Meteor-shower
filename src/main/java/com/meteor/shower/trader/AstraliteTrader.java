package com.meteor.shower.trader;

import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AstraliteTrader {
    
    private static AstraliteTrader instance;
    private final Map<UUID, Long> activeTraders;
    private NPC citizensNPC;
    private ArmorStand armorStandNPC;
    private boolean usingCitizens;
    
    private static final long TRADER_DURATION_MS = 5 * 60 * 1000; // 5 minutes
    private static final long SPAWN_DELAY_MS = 60 * 1000; // 60 seconds after event
    
    public AstraliteTrader() {
        instance = this;
        this.activeTraders = new HashMap<>();
        checkCitizens();
    }
    
    private void checkCitizens() {
        usingCitizens = Bukkit.getPluginManager().getPlugin("Citizens") != null;
    }
    
    public void spawnTraderDelayed(Location location) {
        Bukkit.getScheduler().runTaskLater(
            com.meteor.shower.MeteorShowerPlugin.getInstance(),
            () -> spawnTrader(location),
            1200L // 60 seconds = 1200 ticks
        );
    }
    
    public void spawnTrader(Location location) {
        if (usingCitizens) {
            spawnCitizensNPC(location);
        } else {
            spawnArmorStandNPC(location);
        }
        
        // Auto-despawn after duration
        UUID traderId = UUID.randomUUID();
        activeTraders.put(traderId, System.currentTimeMillis() + TRADER_DURATION_MS);
        
        Bukkit.getScheduler().runTaskLater(
            com.meteor.shower.MeteorShowerPlugin.getInstance(),
            () -> despawnTrader(),
            TRADER_DURATION_MS / 50 // Convert ms to ticks
        );
    }
    
    private void spawnCitizensNPC(Location location) {
        NPC npc = CitizensAPI.getNPCRegistry().createNPC(EntityType.VILLAGER, "§6§lAstralite Trader");
        npc.spawn(location);
        citizensNPC = npc;
    }
    
    private void spawnArmorStandNPC(Location location) {
        ArmorStand stand = (ArmorStand) location.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);
        stand.setCustomName("§6§lAstralite Trader");
        stand.setCustomNameVisible(true);
        stand.setArms(true);
        stand.setBasePlate(false);
        stand.setGravity(false);
        stand.setMarker(true);
        armorStandNPC = stand;
    }
    
    public void despawnTrader() {
        if (usingCitizens && citizensNPC != null) {
            citizensNPC.destroy();
            citizensNPC = null;
        }
        if (armorStandNPC != null && !armorStandNPC.isDead()) {
            armorStandNPC.remove();
            armorStandNPC = null;
        }
        activeTraders.clear();
    }
    
    public boolean isTraderActive() {
        return citizensNPC != null || armorStandNPC != null;
    }
    
    public Inventory createTradeGUI() {
        Inventory gui = Bukkit.createInventory(null, 27, "§6§lAstralite Trader");
        
        // Get trade items from config
        com.meteor.shower.MeteorShowerPlugin plugin = com.meteor.shower.MeteorShowerPlugin.getInstance();
        
        // Placeholder trades - actual items configured via config
        // Row 1: Trade options
        // Row 2: Astralite cost indicators
        
        return gui;
    }
    
    public static AstraliteTrader getInstance() {
        return instance;
    }
}