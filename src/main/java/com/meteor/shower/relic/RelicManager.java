package com.meteor.shower.relic;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class RelicManager {
    
    private static RelicManager instance;
    private final com.meteor.shower.MeteorShowerPlugin plugin;
    private final Map<UUID, RelicData> activeRelics;
    private final Map<UUID, Location> playerCompassTargets;
    private final List<Location> relicSpawnPoints;
    private final Random random;
    
    private boolean eventActive;
    private BukkitTask compassUpdateTask;
    
    private static final String RELIC_TAG = "relic_event";
    private static final String RELIC_ID_KEY = "relic_id";
    
    public RelicManager(com.meteor.shower.MeteorShowerPlugin plugin) {
        this.plugin = plugin;
        this.instance = this;
        this.activeRelics = new HashMap<>();
        this.playerCompassTargets = new HashMap<>();
        this.relicSpawnPoints = new ArrayList<>();
        this.random = new Random();
        this.eventActive = false;
        
        initializeRelicSpawnPoints();
    }
    
    private void initializeRelicSpawnPoints() {
        // Initialize spawn points - actual world locations would be configured
        // This is a placeholder that adds default spawn points
    }
    
    public void startRelicHunt(Location center, int relicCount) {
        if (eventActive) return;
        eventActive = true;
        
        // Spawn relics at random points around the center
        World world = center.getWorld();
        for (int i = 0; i < relicCount; i++) {
            int x = center.getBlockX() + random.nextInt(100) - 50;
            int z = center.getBlockZ() + random.nextInt(100) - 50;
            int y = world.getHighestBlockYAt(x, z) + 1;
            Location relicLoc = new Location(world, x, y, z);
            
            spawnRelic(relicLoc, i);
        }
        
        // Start compass tracking task
        compassUpdateTask = Bukkit.getScheduler().runTaskTimer(plugin, this::updateCompassTargets, 0L, 20L);
        
        plugin.getLogger().info("Relic Hunt started with " + relicCount + " relics");
    }
    
    public void stopRelicHunt() {
        eventActive = false;
        activeRelics.clear();
        playerCompassTargets.clear();
        
        if (compassUpdateTask != null) {
            compassUpdateTask.cancel();
            compassUpdateTask = null;
        }
    }
    
    private void spawnRelic(Location location, int relicId) {
        // Create relic item
        ItemStack relic = createRelicItem(relicId);
        
        // Drop the relic in the world
        location.getWorld().dropItemNaturally(location, relic);
        
        activeRelics.put(UUID.randomUUID(), new RelicData(relicId, location.clone()));
    }
    
    public ItemStack createRelicItem(int relicId) {
        ItemStack relic = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = relic.getItemMeta();
        
        // Set custom name
        meta.setDisplayName("§6§lRelic of Power §7[# " + relicId + "]");
        
        // Set lore
        meta.setLore(Arrays.asList(
            "§7An ancient relic infused with",
            "§7meteor shower energy...",
            "",
            "§eCollect at the Altar to claim rewards!"
        ));
        
        // Add PersistentDataContainer tag
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(new org.bukkit.NamespacedKey(plugin, RELIC_TAG), PersistentDataType.BOOLEAN, true);
        pdc.set(new org.bukkit.NamespacedKey(plugin, RELIC_ID_KEY), PersistentDataType.INTEGER, relicId);
        
        relic.setItemMeta(meta);
        return relic;
    }
    
    public boolean isRelicItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        return pdc.get(new org.bukkit.NamespacedKey(plugin, RELIC_TAG), PersistentDataType.BOOLEAN) == Boolean.TRUE;
    }
    
    public int getRelicId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return -1;
        
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        Integer id = pdc.get(new org.bukkit.NamespacedKey(plugin, RELIC_ID_KEY), PersistentDataType.INTEGER);
        return id != null ? id : -1;
    }
    
    public ItemStack createRelicCompass(Player player) {
        ItemStack compass = new ItemStack(Material.COMPASS);
        ItemMeta meta = compass.getItemMeta();
        
        meta.setDisplayName("§6§lHunter's Compass");
        meta.setLore(Arrays.asList(
            "§7Points to the nearest Relic",
            "",
            "§eRight-click to track relics"
        ));
        
        compass.setItemMeta(meta);
        
        // Store compass assignment
        playerCompassTargets.put(player.getUniqueId(), null);
        
        return compass;
    }
    
    public void updateCompassTargets() {
        for (Map.Entry<UUID, Location> entry : playerCompassTargets.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || !player.isOnline()) continue;
            
            // Find nearest relic
            Location nearest = findNearestRelic(player.getLocation());
            entry.setValue(nearest);
            
            // Update compass lodestone if found
            if (nearest != null) {
                ItemStack compass = findCompassInHand(player);
                if (compass != null && compass.getItemMeta() instanceof org.bukkit.inventory.meta.CompassMeta compassMeta) {
                    compassMeta.setLodestone(nearest);
                    compassMeta.setLodestoneTracked(false);
                    compass.setItemMeta(compassMeta);
                }
            }
        }
    }
    
    private Location findNearestRelic(Location playerLoc) {
        Location nearest = null;
        double nearestDist = Double.MAX_VALUE;
        
        for (RelicData relic : activeRelics.values()) {
            double dist = playerLoc.distance(relic.location);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = relic.location;
            }
        }
        
        return nearest;
    }
    
    private ItemStack findCompassInHand(Player player) {
        // Check main hand
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand.getType() == Material.COMPASS) return mainHand;
        
        // Check off hand
        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (offHand.getType() == Material.COMPASS) return offHand;
        
        return null;
    }
    
    public void onRelicPickedUp(UUID relicId, Player player) {
        // Remove relic from active list
        activeRelics.remove(relicId);
        
        // Spawn guardian
        spawnGuardian(player.getLocation());
        
        // Check if all relics collected
        if (activeRelics.isEmpty()) {
            plugin.getServer().broadcastMessage("§a§lAll relics have been collected! Visit the Altar!");
        }
    }
    
    private void spawnGuardian(Location location) {
        // Spawn a guardian to guard the area
        org.bukkit.entity.Guardian guardian = location.getWorld().spawn(location, org.bukkit.entity.Guardian.class);
        guardian.setCustomName("§4§lRelic Guardian");
        guardian.setCustomNameVisible(true);
        guardian.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).setBaseValue(100);
        guardian.setHealth(100);
    }
    
    public void registerAltar(Location location, AltarType type) {
        // Register altar for relic turn-in
        // This would be integrated with the event system
    }
    
    public boolean isEventActive() {
        return eventActive;
    }
    
    private static class RelicData {
        int id;
        Location location;
        
        RelicData(int id, Location location) {
            this.id = id;
            this.location = location;
        }
    }
    
    public enum AltarType {
        NORMAL,
        HELL
    }
}