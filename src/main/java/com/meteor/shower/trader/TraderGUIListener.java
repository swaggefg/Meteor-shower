package com.meteor.shower.trader;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TraderGUIListener implements Listener {
    
    private static final Map<Player, Integer> TRADE_OPTIONS = new HashMap<>();
    
    // Trade configuration - maps slot to trade (astralite cost, reward item)
    private static final Map<Integer, TradeOffer> TRADES = new HashMap<>();
    
    static {
        // Initialize default trades
        TRADES.put(10, new TradeOffer(5, new ItemStack(Material.DIAMOND_SWORD), "§bAstralite Sword"));
        TRADES.put(12, new TradeOffer(8, new ItemStack(Material.DIAMOND_HELMET), "§bAstralite Helmet"));
        TRADES.put(14, new TradeOffer(8, new ItemStack(Material.DIAMOND_CHESTPLATE), "§bAstralite Chestplate"));
        TRADES.put(16, new TradeOffer(7, new ItemStack(Material.DIAMOND_LEGGINGS), "§bAstralite Leggings"));
        TRADES.put(20, new TradeOffer(6, new ItemStack(Material.DIAMOND_BOOTS), "§bAstralite Boots"));
        TRADES.put(22, new TradeOffer(15, new ItemStack(Material.NETHERITE_SWORD), "§5§lAncient Blade"));
        TRADES.put(24, new TradeOffer(25, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE), "§6§lMeteor Apple"));
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractAtEntityEvent event) {
        // Check if player right-clicked the trader NPC
        // For Citizens NPCs or ArmorStand traders
        if (AstraliteTrader.getInstance().isTraderActive()) {
            if (event.getRightClicked().getCustomName() != null && 
                event.getRightClicked().getCustomName().contains("Astralite Trader")) {
                event.setCancelled(true);
                event.getPlayer().openInventory(createTradeGUI());
            }
        }
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals("§6§lAstralite Trader")) {
            event.setCancelled(true);
            
            if (!(event.getWhoClicked() instanceof Player player)) return;
            if (event.getCurrentItem() == null) return;
            
            int slot = event.getRawSlot();
            TradeOffer trade = TRADES.get(slot);
            
            if (trade != null) {
                processTrade(player, trade);
            }
        }
    }
    
    private void processTrade(Player player, TradeOffer trade) {
        ItemStack astralite = new ItemStack(Material.BLAZE_POWDER); // Astralite represented as Blaze Powder
        int astraliteCount = countItem(player.getInventory(), Material.BLAZE_POWDER);
        
        if (astraliteCount >= trade.astraliteCost) {
            // Remove astralite
            removeItems(player.getInventory(), Material.BLAZE_POWDER, trade.astraliteCost);
            
            // Give reward
            ItemStack reward = trade.reward.clone();
            player.getInventory().addItem(reward);
            
            player.sendMessage("§a§l✓ §aTrade successful! You received " + trade.rewardName);
        } else {
            player.sendMessage("§c§l✗ §cYou need " + trade.astraliteCost + " Astralite for this trade!");
        }
    }
    
    private int countItem(org.bukkit.inventory.PlayerInventory inv, Material material) {
        int count = 0;
        for (ItemStack item : inv.getContents()) {
            if (item != null && item.getType() == material) {
                count += item.getAmount();
            }
        }
        return count;
    }
    
    private void removeItems(org.bukkit.inventory.PlayerInventory inv, Material material, int amount) {
        int remaining = amount;
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            if (contents[i] != null && contents[i].getType() == material) {
                int remove = Math.min(contents[i].getAmount(), remaining);
                contents[i].setAmount(contents[i].getAmount() - remove);
                remaining -= remove;
                if (contents[i].getAmount() <= 0) {
                    contents[i] = null;
                }
            }
        }
        inv.setContents(contents);
    }
    
    private Inventory createTradeGUI() {
        Inventory gui = Bukkit.createInventory(null, 36, "§6§lAstralite Trader");
        
        // Fill border with glass panes
        ItemStack filler = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        for (int i : new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 27, 28, 29, 30, 31, 32, 33, 34, 35}) {
            gui.setItem(i, filler);
        }
        
        // Add trade items
        for (Map.Entry<Integer, TradeOffer> entry : TRADES.entrySet()) {
            TradeOffer trade = entry.getValue();
            ItemStack display = createTradeDisplay(trade);
            gui.setItem(entry.getKey(), display);
        }
        
        return gui;
    }
    
    private ItemStack createTradeDisplay(TradeOffer trade) {
        ItemStack item = trade.reward.clone();
        ItemMeta meta = item.getItemMeta();
        meta.setLore(Arrays.asList(
            "",
            "§7Cost: §e" + trade.astraliteCost + " Astralite",
            "",
            "§aClick to purchase"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    private static class TradeOffer {
        int astraliteCost;
        ItemStack reward;
        String rewardName;
        
        TradeOffer(int cost, ItemStack reward, String name) {
            this.astraliteCost = cost;
            this.reward = reward;
            this.rewardName = name;
        }
    }
}