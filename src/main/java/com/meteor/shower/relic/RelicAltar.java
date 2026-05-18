package com.meteor.shower.relic;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class RelicAltar {
    
    private static final Map<Location, RelicAltar> altars = new HashMap<>();
    
    private final Location location;
    private final RelicManager.AltarType type;
    private boolean active;
    
    public RelicAltar(Location location, RelicManager.AltarType type) {
        this.location = location;
        this.type = type;
        this.active = true;
        altars.put(location, this);
    }
    
    public static RelicAltar getAltarAt(Location loc) {
        return altars.get(loc);
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public boolean processRelicTurnIn(Player player, ItemStack relic) {
        if (!active) return false;
        
        // Verify it's a relic
        if (!RelicManager.getInstance().isRelicItem(relic)) {
            return false;
        }
        
        int relicId = RelicManager.getInstance().getRelicId(relic);
        
        // Remove relic from player
        player.getInventory().removeItem(relic);
        
        // Determine reward based on altar type
        ItemStack reward = generateReward(relicId);
        
        // Give reward
        player.getInventory().addItem(reward);
        
        // Effects
        location.getWorld().playSound(location, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.0f);
        location.getWorld().spawnParticle(Particle.END_ROD, location.clone().add(0, 1, 0), 50);
        location.getWorld().spawnParticle(Particle.FIREWORK, location.clone().add(0, 1, 0), 30);
        
        player.sendMessage("§a§l✓ §aYou offered the relic at the altar!");
        player.sendMessage("§eYou received: " + reward.getItemMeta().getDisplayName());
        
        return true;
    }
    
    private ItemStack generateReward(int relicId) {
        // Generate reward based on altar type and relic ID
        switch (type) {
            case HELL:
                return generateHellReward(relicId);
            case NORMAL:
            default:
                return generateNormalReward(relicId);
        }
    }
    
    private ItemStack generateNormalReward(int relicId) {
        // Normal altar rewards
        switch (relicId % 5) {
            case 0:
                ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
                applyEnchantments(sword, new java.util.HashMap<org.bukkit.enchantments.Enchantment, Integer>() {{
                    put(org.bukkit.enchantments.Enchantment.DAMAGE_ALL, 3);
                    put(org.bukkit.enchantments.Enchantment.FIRE_ASPECT, 1);
                }});
                return sword;
            case 1:
                ItemStack bow = new ItemStack(Material.BOW);
                applyEnchantments(bow, new java.util.HashMap<org.bukkit.enchantments.Enchantment, Integer>() {{
                    put(org.bukkit.enchantments.Enchantment.ARROW_DAMAGE, 3);
                    put(org.bukkit.enchantments.Enchantment.ARROW_FIRE, 1);
                }});
                return bow;
            case 2:
                ItemStack armor = new ItemStack(Material.DIAMOND_CHESTPLATE);
                applyEnchantments(armor, new java.util.HashMap<org.bukkit.enchantments.Enchantment, Integer>() {{
                    put(org.bukkit.enchantments.Enchantment.PROTECTION_ENVIRONMENTAL, 3);
                }});
                return armor;
            case 3:
                return new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 3);
            default:
                ItemStack xpBottles = new ItemStack(Material.EXPERIENCE_BOTTLE, 30);
                return xpBottles;
        }
    }
    
    private ItemStack generateHellReward(int relicId) {
        // Hell altar rewards - more powerful
        ItemStack reward;
        
        switch (relicId % 4) {
            case 0:
                reward = new ItemStack(Material.NETHERITE_SWORD);
                applyEnchantments(reward, new java.util.HashMap<org.bukkit.enchantments.Enchantment, Integer>() {{
                    put(org.bukkit.enchantments.Enchantment.DAMAGE_ALL, 4);
                    put(org.bukkit.enchantments.Enchantment.FIRE_ASPECT, 2);
                    put(org.bukkit.enchantments.Enchantment.SWEEPING_EDGE, 2);
                }});
                break;
            case 1:
                reward = new ItemStack(Material.NETHERITE_CHESTPLATE);
                applyEnchantments(reward, new java.util.HashMap<org.bukkit.enchantments.Enchantment, Integer>() {{
                    put(org.bukkit.enchantments.Enchantment.PROTECTION_ENVIRONMENTAL, 4);
                    put(org.bukkit.enchantments.Enchantment.THORNS, 2);
                }});
                break;
            case 2:
                reward = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 5);
                break;
            default:
                reward = new ItemStack(Material.NETHER_STAR, 2);
                break;
        }
        
        return reward;
    }
    
    private void applyEnchantments(ItemStack item, Map<org.bukkit.enchantments.Enchantment, Integer> enchantments) {
        item.addUnsafeEnchantments(enchantments);
    }
    
    public Location getLocation() {
        return location;
    }
    
    public RelicManager.AltarType getType() {
        return type;
    }
    
    public static void createAltar(Location location, RelicManager.AltarType type) {
        // Create the altar structure
        // Build a small pillar structure
        location.getBlock().setType(Material.BEACON);
        location.clone().add(0, -1, 0).getBlock().setType(Material.BEDROCK);
        location.clone().add(-1, 0, 0).getBlock().setType(Material.IRON_BLOCK);
        location.clone().add(1, 0, 0).getBlock().setType(Material.IRON_BLOCK);
        location.clone().add(0, 0, -1).getBlock().setType(Material.IRON_BLOCK);
        location.clone().add(0, 0, 1).getBlock().setType(Material.IRON_BLOCK);
        
        // Create altar object
        new RelicAltar(location, type);
    }
}