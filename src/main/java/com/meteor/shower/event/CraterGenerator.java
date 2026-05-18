package com.meteor.shower.event;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

public class CraterGenerator {
    
    private static final List<Material> PROTECTED_MATERIALS = List.of(
        Material.BEDROCK,
        Material.BARRIER,
        Material.END_PORTAL_FRAME,
        Material.NETHER_PORTAL
    );
    
    public static void generateCrater(Location center, int radius) {
        World world = center.getWorld();
        int centerX = center.getBlockX();
        int centerY = center.getBlockY();
        int centerZ = center.getBlockZ();
        
        // Generate sphere of blocks to remove
        List<BlockData> affectedBlocks = new ArrayList<>();
        
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    double distance = Math.sqrt(x * x + y * y + z * z);
                    if (distance <= radius) {
                        Block block = world.getBlockAt(centerX + x, centerY + y, centerZ + z);
                        
                        // Skip protected materials
                        if (PROTECTED_MATERIALS.contains(block.getType())) {
                            continue;
                        }
                        
                        // Skip if WorldGuard protection exists (check via session if available)
                        if (isWorldGuardProtected(block)) {
                            continue;
                        }
                        
                        affectedBlocks.add(new BlockData(block.getLocation(), block.getType()));
                        block.setType(Material.AIR);
                    }
                }
            }
        }
        
        // Add lava pool at bottom of crater for dramatic effect
        for (int x = -radius/2; x <= radius/2; x++) {
            for (int z = -radius/2; z <= radius/2; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance <= radius/2) {
                    Block lavaBlock = world.getBlockAt(centerX + x, centerY - 1, centerZ + z);
                    if (lavaBlock.getType() == Material.AIR) {
                        lavaBlock.setType(Material.MAGMA_BLOCK);
                    }
                }
            }
        }
    }
    
    private static boolean isWorldGuardProtected(Block block) {
        // This will be implemented using WorldGuard API
        // For now, we'll check if the plugin is loaded
        try {
            Class<?> managerClass = Class.forName("com.sk89q.worldguard.protection.ProtectionManager");
            // When WorldGuard is loaded, we'd check protection status here
            return false; // Placeholder - actual implementation would check WG
        } catch (ClassNotFoundException e) {
            return false; // WorldGuard not loaded
        }
    }
    
    private static class BlockData {
        final Location location;
        final Material material;
        
        BlockData(Location location, Material material) {
            this.location = location;
            this.material = material;
        }
    }
}