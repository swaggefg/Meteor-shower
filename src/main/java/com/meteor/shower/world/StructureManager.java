package com.meteor.shower.world;

import com.meteor.shower.MeteorShowerPlugin;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.Dispenser;
import org.bukkit.block.data.type.Chest.Type;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.io.File;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;

/**
 * Manages spawning custom structures from schematics
 * with custom loot chests in the Overworld and Nether.
 */
public class StructureManager {

    private static final Random RANDOM = ThreadLocalRandom.current();
    private static final Map<Location, StructureData> PLACED_STRUCTURES = new HashMap<>();
    private static final List<StructureTemplate> REGISTERED_TEMPLATES = new ArrayList<>();

    /**
     * Initialize the structure manager and register default structures.
     */
    public static void initialize(MeteorShowerPlugin plugin) {
        SchematicLoader.initialize(plugin);

        // Register default structure templates
        registerDefaultTemplates(plugin);

        plugin.getLogger().info("StructureManager initialized with " + REGISTERED_TEMPLATES.size() + " templates.");
    }

    private static void registerDefaultTemplates(MeteorShowerPlugin plugin) {
        // Overworld structures
        REGISTERED_TEMPLATES.add(new StructureTemplate(
            "overworld_ruin",
            "§6Ancient Ruin",
            World.Environment.NORMAL,
            15, // spawn weight
            new LootPool[]{
                new LootPool(4, 8, new LootEntry[]{
                    new LootEntry(new ItemStack(Material.IRON_INGOT, 3 + RANDOM.nextInt(5)), 30),
                    new LootEntry(new ItemStack(Material.GOLD_INGOT, 2 + RANDOM.nextInt(3)), 20),
                    new LootEntry(new ItemStack(Material.DIAMOND, 1), 5),
                    new LootEntry(new ItemStack(Material.EMERALD, 2 + RANDOM.nextInt(3)), 15),
                    new LootEntry(new ItemStack(Material.BONE, 5 + RANDOM.nextInt(10)), 25),
                    new LootEntry(new ItemStack(Material.ROTTEN_FLESH, 3 + RANDOM.nextInt(7)), 25),
                    new LootEntry(new ItemStack(Material.EXPERIENCE_BOTTLE, 3 + RANDOM.nextInt(5)), 20),
                    new LootEntry(new ItemStack(Material.ARROW, 5 + RANDOM.nextInt(10)), 20),
                }),
                new LootPool(2, 4, new LootEntry[]{
                    new LootEntry(new ItemStack(Material.DIAMOND_SWORD), 2),
                    new LootEntry(new ItemStack(Material.IRON_CHESTPLATE), 5),
                    new LootEntry(new ItemStack(Material.BOW), 8),
                    new LootEntry(new ItemStack(Material.GOLDEN_APPLE, 1), 5),
                    new LootEntry(new ItemStack(Material.ENCHANTED_BOOK), 3),
                })
            },
            50, // min distance between structures
            true // ignore air when pasting
        ));

        REGISTERED_TEMPLATES.add(new StructureTemplate(
            "desert_temple_v2",
            "§eDesert Temple",
            World.Environment.NORMAL,
            10,
            new LootPool[]{
                new LootPool(6, 12, new LootEntry[]{
                    new LootEntry(new ItemStack(Material.GOLD_INGOT, 4 + RANDOM.nextInt(8)), 25),
                    new LootEntry(new ItemStack(Material.DIAMOND, 2 + RANDOM.nextInt(4)), 8),
                    new LootEntry(new ItemStack(Material.EMERALD, 3 + RANDOM.nextInt(6)), 20),
                    new LootEntry(new ItemStack(Material.BONE, 8 + RANDOM.nextInt(12)), 30),
                    new LootEntry(new ItemStack(Material.ROTTEN_FLESH, 5 + RANDOM.nextInt(10)), 25),
                    new LootEntry(new ItemStack(Material.SPIDER_EYE, 2 + RANDOM.nextInt(5)), 20),
                    new LootEntry(new ItemStack(Material.EXPERIENCE_BOTTLE, 5 + RANDOM.nextInt(10)), 25),
                    new LootEntry(new ItemStack(Material.ENCHANTED_GOLDEN_APPLE), 1),
                }),
                new LootPool(1, 3, new LootEntry[]{
                    new LootEntry(new ItemStack(Material.DIAMOND_CHESTPLATE), 2),
                    new LootEntry(new ItemStack(Material.IRON_SWORD), 8),
                    new LootEntry(new ItemStack(Material.BOW), 10),
                    new LootEntry(new ItemStack(Material.TOTEM_OF_UNDYING), 1),
                })
            },
            75,
            true
        ));

        // Nether structures
        REGISTERED_TEMPLATES.add(new StructureTemplate(
            "nether_fortress_outpost",
            "§4Nether Fortress Outpost",
            World.Environment.NETHER,
            12,
            new LootPool[]{
                new LootPool(4, 8, new LootEntry[]{
                    new LootEntry(new ItemStack(Material.GOLD_INGOT, 3 + RANDOM.nextInt(6)), 25),
                    new LootEntry(new ItemStack(Material.NETHERITE_SCRAP, 1), 3),
                    new LootEntry(new ItemStack(Material.OBSIDIAN, 3 + RANDOM.nextInt(5)), 20),
                    new LootEntry(new ItemStack(Material.BLAZE_ROD, 2 + RANDOM.nextInt(4)), 20),
                    new LootEntry(new ItemStack(Material.GHAST_TEAR, 1 + RANDOM.nextInt(2)), 10),
                    new LootEntry(new ItemStack(Material.QUARTZ, 10 + RANDOM.nextInt(15)), 30),
                    new LootEntry(new ItemStack(Material.EXPERIENCE_BOTTLE, 8 + RANDOM.nextInt(10)), 25),
                    new LootEntry(new ItemStack(Material.MAGMA_CREAM, 2 + RANDOM.nextInt(4)), 15),
                }),
                new LootPool(2, 4, new LootEntry[]{
                    new LootEntry(new ItemStack(Material.NETHERITE_SWORD), 1),
                    new LootEntry(new ItemStack(Material.DIAMOND_HELMET), 2),
                    new LootEntry(new ItemStack(Material.FIRE_RESISTANCE_POTION), 8),
                    new LootEntry(new ItemStack(Material.GOLDEN_APPLE), 5),
                    new LootEntry(new ItemStack(Material.ENCHANTED_BOOK), 4),
                })
            },
            60,
            true
        ));
    }

    /**
     * Spawn a structure at the given location.
     * Will attempt to find a suitable schematic, paste it, and populate loot chests.
     *
     * @param template The structure template to spawn
     * @param location The target location
     * @return The structure data if placement was successful
     */
    public static StructureData spawnStructure(StructureTemplate template, Location location) {
        String schematicFile = template.schematicName + ".schem";

        // Try loading with .schem extension
        Clipboard clipboard = SchematicLoader.loadSchematic(schematicFile);
        if (clipboard == null) {
            // Try .schematic
            clipboard = SchematicLoader.loadSchematic(template.schematicName + ".schematic");
        }
        if (clipboard == null) {
            // Try just the name
            clipboard = SchematicLoader.loadSchematic(template.schematicName);
        }

        if (clipboard == null) {
            MeteorShowerPlugin.getInstance().getLogger().warning(
                "Cannot spawn structure '" + template.schematicName + "' - schematic not found."
            );

            // Create a fallback structure if no schematic exists
            return spawnFallbackStructure(template, location);
        }

        // Paste the schematic
        boolean success = SchematicLoader.pasteSchematic(clipboard, location, template.ignoreAir);
        if (!success) {
            return null;
        }

        // Create structure data
        StructureData data = new StructureData(template, location, template.displayName);
        PLACED_STRUCTURES.put(location, data);

        // Populate loot chests within the structure
        populateLootChests(template, clipboard, location);

        // Spawn effect
        location.getWorld().spawnParticle(
            org.bukkit.Particle.ENCHANT,
            location.clone().add(0.5, 1, 0.5),
            100, 2, 1, 2, 1
        );
        location.getWorld().playSound(
            location, org.bukkit.Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 0.8f
        );

        MeteorShowerPlugin.getInstance().getLogger().info(
            "Structure spawned: " + template.displayName + " at " + location
        );

        return data;
    }

    /**
     * Fallback structure generator when schematic files aren't available.
     * Creates a simple structure with loot chests.
     */
    private static StructureData spawnFallbackStructure(StructureTemplate template, Location location) {
        World world = location.getWorld();
        int bx = location.getBlockX();
        int by = location.getBlockY();
        int bz = location.getBlockZ();

        // Create a simple structure based on environment
        Material floorMaterial = template.environment == World.Environment.NETHER
            ? Material.NETHER_BRICKS : Material.STONE_BRICKS;
        Material wallMaterial = template.environment == World.Environment.NETHER
            ? Material.POLISHED_BLACKSTONE_BRICKS : Material.CHISELED_STONE_BRICKS;

        // Build a small room (5x4x5)
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                // Floor
                world.getBlockAt(bx + x, by, bz + z).setType(floorMaterial);
                // Ceiling
                world.getBlockAt(bx + x, by + 3, bz + z).setType(floorMaterial);
            }
        }

        // Walls
        for (int y = 1; y < 3; y++) {
            for (int x = 0; x < 5; x++) {
                world.getBlockAt(bx + x, by + y, bz).setType(wallMaterial);
                world.getBlockAt(bx + x, by + y, bz + 4).setType(wallMaterial);
            }
            for (int z = 0; z < 5; z++) {
                world.getBlockAt(bx, by + y, bz + z).setType(wallMaterial);
                world.getBlockAt(bx + 4, by + y, bz + z).setType(wallMaterial);
            }
        }

        // Doorway
        world.getBlockAt(bx + 2, by + 1, bz).setType(Material.AIR);
        world.getBlockAt(bx + 2, by + 2, bz).setType(Material.AIR);

        // Torches on walls
        world.getBlockAt(bx + 1, by + 2, bz).setType(Material.TORCH);
        world.getBlockAt(bx + 3, by + 2, bz).setType(Material.TORCH);

        // Place loot chests
        Location chestLoc1 = new Location(world, bx + 1, by + 1, bz + 2);
        Location chestLoc2 = new Location(world, bx + 3, by + 1, bz + 2);

        Block chestBlock1 = chestLoc1.getBlock();
        Block chestBlock2 = chestLoc2.getBlock();

        chestBlock1.setType(Material.CHEST);
        chestBlock2.setType(Material.CHEST);

        // Fill with loot
        fillChestWithLoot(chestLoc1, template.lootPools);
        fillChestWithLoot(chestLoc2, template.lootPools);

        StructureData data = new StructureData(template, location, template.displayName + " (Fallback)");
        PLACED_STRUCTURES.put(location, data);

        return data;
    }

    /**
     * Scan a pasted clipboard area and populate all chests with loot.
     */
    private static void populateLootChests(StructureTemplate template, Clipboard clipboard, Location pasteLocation) {
        if (clipboard == null) return;

        BlockVector3 clipboardOrigin = clipboard.getOrigin();
        BlockVector3 clipboardMin = clipboard.getMinimumPoint();
        BlockVector3 clipboardMax = clipboard.getMaximumPoint();
        World world = pasteLocation.getWorld();

        // Scan the pasted area for chests and dispensers
        int offsetX = pasteLocation.getBlockX() - clipboardOrigin.getBlockX();
        int offsetY = pasteLocation.getBlockY() - clipboardOrigin.getBlockY();
        int offsetZ = pasteLocation.getBlockZ() - clipboardOrigin.getBlockZ();

        int minX = Math.min(clipboardMin.getBlockX(), clipboardMax.getBlockX());
        int minY = Math.min(clipboardMin.getBlockY(), clipboardMax.getBlockY());
        int minZ = Math.min(clipboardMin.getBlockZ(), clipboardMax.getBlockZ());
        int maxX = Math.max(clipboardMin.getBlockX(), clipboardMax.getBlockX());
        int maxY = Math.max(clipboardMin.getBlockY(), clipboardMax.getBlockY());
        int maxZ = Math.max(clipboardMin.getBlockZ(), clipboardMax.getBlockZ());

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Block worldBlock = world.getBlockAt(
                        x + offsetX,
                        y + offsetY,
                        z + offsetZ
                    );

                    if (worldBlock.getType() == Material.CHEST
                        || worldBlock.getType() == Material.TRAPPED_CHEST
                        || worldBlock.getType() == Material.DISPENSER) {

                        Location chestLocation = worldBlock.getLocation();
                        fillChestWithLoot(chestLocation, template.lootPools);
                    }
                }
            }
        }
    }

    /**
     * Fill a chest with loot from configured loot pools.
     */
    private static void fillChestWithLoot(Location chestLocation, LootPool[] lootPools) {
        Block block = chestLocation.getBlock();
        BlockState state = block.getState();

        Inventory inventory = null;
        if (state instanceof Chest) {
            inventory = ((Chest) state).getInventory();
        } else if (state instanceof Dispenser) {
            inventory = ((Dispenser) state).getInventory();
        }

        if (inventory == null) return;

        inventory.clear();

        // Fill using loot pools
        for (LootPool pool : lootPools) {
            int itemCount = pool.minItems + RANDOM.nextInt(pool.maxItems - pool.minItems + 1);

            for (int i = 0; i < itemCount; i++) {
                ItemStack item = pool.rollItem();
                if (item != null) {
                    int slot = RANDOM.nextInt(inventory.getSize());
                    inventory.setItem(slot, item);
                }
            }
        }
    }

    /**
     * Choose a random location for a structure in the given world.
     */
    public static Location findStructureLocation(StructureTemplate template, World world, Location center, int searchRadius) {
        for (int attempt = 0; attempt < 20; attempt++) {
            int x = center.getBlockX() + RANDOM.nextInt(searchRadius * 2) - searchRadius;
            int z = center.getBlockZ() + RANDOM.nextInt(searchRadius * 2) - searchRadius;

            int y;
            if (template.environment == World.Environment.NETHER) {
                // In the Nether, find a suitable spot on the ceiling/floor
                y = 32 + RANDOM.nextInt(64);
            } else {
                y = world.getHighestBlockYAt(x, z) - 1;
            }

            Location loc = new Location(world, x, y, z);

            // Check distance from other structures
            if (!isTooCloseToOtherStructures(loc, template.minDistance)) {
                return loc;
            }
        }
        return null;
    }

    /**
     * Pick a random structure template for the given world environment.
     */
    public static StructureTemplate pickRandomTemplate(World.Environment environment) {
        List<StructureTemplate> validTemplates = REGISTERED_TEMPLATES.stream()
            .filter(t -> t.environment == environment)
            .toList();

        if (validTemplates.isEmpty()) return null;

        // Weighted random selection
        int totalWeight = validTemplates.stream().mapToInt(t -> t.spawnWeight).sum();
        int roll = RANDOM.nextInt(totalWeight);

        int cumulative = 0;
        for (StructureTemplate template : validTemplates) {
            cumulative += template.spawnWeight;
            if (roll < cumulative) {
                return template;
            }
        }

        return validTemplates.get(validTemplates.size() - 1);
    }

    private static boolean isTooCloseToOtherStructures(Location location, int minDistance) {
        int minDistSq = minDistance * minDistance;
        for (StructureData data : PLACED_STRUCTURES.values()) {
            if (data.getLocation().getWorld().equals(location.getWorld())) {
                double distSq = data.getLocation().distanceSquared(location);
                if (distSq < minDistSq) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<StructureTemplate> getRegisteredTemplates() {
        return new ArrayList<>(REGISTERED_TEMPLATES);
    }

    public static Map<Location, StructureData> getPlacedStructures() {
        return new HashMap<>(PLACED_STRUCTURES);
    }

    public static void removeStructure(Location location) {
        PLACED_STRUCTURES.remove(location);
    }

    public static void clearAll() {
        PLACED_STRUCTURES.clear();
    }

    /**
     * Data for a loot pool entry (weighted item).
     */
    public static class LootEntry {
        final ItemStack item;
        final int weight;

        public LootEntry(ItemStack item, int weight) {
            this.item = item;
            this.weight = weight;
        }
    }

    /**
     * A loot pool with a number of weighted item entries.
     */
    public static class LootPool {
        final int minItems;
        final int maxItems;
        final LootEntry[] entries;
        private final int totalWeight;

        public LootPool(int minItems, int maxItems, LootEntry[] entries) {
            this.minItems = minItems;
            this.maxItems = maxItems;
            this.entries = entries;
            this.totalWeight = java.util.Arrays.stream(entries).mapToInt(e -> e.weight).sum();
        }

        public ItemStack rollItem() {
            if (entries.length == 0 || totalWeight == 0) return null;
            int roll = RANDOM.nextInt(totalWeight);
            int cumulative = 0;
            for (LootEntry entry : entries) {
                cumulative += entry.weight;
                if (roll < cumulative) {
                    return entry.item.clone();
                }
            }
            return entries[entries.length - 1].item.clone();
        }
    }

    /**
     * Template for a structure that can be spawned.
     */
    public static class StructureTemplate {
        final String schematicName;
        final String displayName;
        final World.Environment environment;
        final int spawnWeight;
        final LootPool[] lootPools;
        final int minDistance;
        final boolean ignoreAir;

        public StructureTemplate(String schematicName, String displayName,
                                World.Environment environment, int spawnWeight,
                                LootPool[] lootPools, int minDistance,
                                boolean ignoreAir) {
            this.schematicName = schematicName;
            this.displayName = displayName;
            this.environment = environment;
            this.spawnWeight = spawnWeight;
            this.lootPools = lootPools;
            this.minDistance = minDistance;
            this.ignoreAir = ignoreAir;
        }
    }

    /**
     * Data for a placed structure.
     */
    public static class StructureData {
        private final StructureTemplate template;
        private final Location location;
        private final String name;
        private final long placedAt;

        public StructureData(StructureTemplate template, Location location, String name) {
            this.template = template;
            this.location = location;
            this.name = name;
            this.placedAt = System.currentTimeMillis();
        }

        public StructureTemplate getTemplate() { return template; }
        public Location getLocation() { return location; }
        public String getName() { return name; }
        public long getPlacedAt() { return placedAt; }
    }
}
