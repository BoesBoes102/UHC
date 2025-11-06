package com.boes.uhc.listeners;

import com.boes.uhc.game.Game;
import com.boes.uhc.game.GameState;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class EventTwistListener implements Listener {
    private final Game game;

    private static final Set<Material> ORE_BLOCKS = Set.of(
            Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
            Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
            Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
            Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE
    );

    private static final Set<Material> LOG_BLOCKS = Set.of(
            Material.OAK_LOG, Material.SPRUCE_LOG, Material.BIRCH_LOG, Material.JUNGLE_LOG,
            Material.ACACIA_LOG, Material.DARK_OAK_LOG, Material.MANGROVE_LOG, Material.CHERRY_LOG,
            Material.PALE_OAK_LOG
    );

    private static final Map<Material, Material> ORE_COOKED = Map.ofEntries(
            Map.entry(Material.IRON_ORE, Material.IRON_INGOT),
            Map.entry(Material.DEEPSLATE_IRON_ORE, Material.IRON_INGOT),
            Map.entry(Material.GOLD_ORE, Material.GOLD_INGOT),
            Map.entry(Material.DEEPSLATE_GOLD_ORE, Material.GOLD_INGOT),
            Map.entry(Material.COPPER_ORE, Material.COPPER_INGOT),
            Map.entry(Material.DEEPSLATE_COPPER_ORE, Material.COPPER_INGOT)
    );

    private static final Set<Material> TOOLS = Set.of(
            Material.WOODEN_AXE, Material.STONE_AXE, Material.IRON_AXE, Material.GOLDEN_AXE, Material.DIAMOND_AXE, Material.NETHERITE_AXE,
            Material.WOODEN_PICKAXE, Material.STONE_PICKAXE, Material.IRON_PICKAXE, Material.GOLDEN_PICKAXE, Material.DIAMOND_PICKAXE, Material.NETHERITE_PICKAXE,
            Material.WOODEN_SHOVEL, Material.STONE_SHOVEL, Material.IRON_SHOVEL, Material.GOLDEN_SHOVEL, Material.DIAMOND_SHOVEL, Material.NETHERITE_SHOVEL
    );

    public EventTwistListener(Game game) {
        this.game = game;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!game.isGameRunning() || game.getState() == GameState.COUNTDOWN) {
            return;
        }

        Block block = event.getBlock();
        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();

        if (TOOLS.contains(tool.getType())) {
            applyToolEnchantments(tool);
        }

        if (ORE_BLOCKS.contains(block.getType())) {
            breakVein(block, player);
        }

        if (LOG_BLOCKS.contains(block.getType())) {
            breakTree(block, player);
        }

        if (ORE_COOKED.containsKey(block.getType())) {
            handleAutoCookOre(event, block, player, tool);
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (!game.isGameRunning() || game.getState() == GameState.COUNTDOWN) {
            return;
        }

        List<ItemStack> drops = event.getDrops();
        List<ItemStack> newDrops = new ArrayList<>();

        for (ItemStack drop : drops) {
            Material cookedVersion = getCookedMobDrop(drop.getType());
            if (cookedVersion != null) {
                ItemStack cooked = new ItemStack(cookedVersion, drop.getAmount());
                newDrops.add(cooked);
            } else {
                newDrops.add(drop);
            }
        }

        drops.clear();
        drops.addAll(newDrops);
    }

    @EventHandler
    public void onBlockFade(BlockFadeEvent event) {
        if (!game.isGameRunning() || game.getState() == GameState.COUNTDOWN) {
            return;
        }

        Block block = event.getBlock();
        if (block.getType().name().contains("LEAVES")) {
            event.setCancelled(true);
            Bukkit.getScheduler().scheduleSyncDelayedTask(game.getPlugin(), () -> {
                if (block.getType().name().contains("LEAVES")) {
                    block.breakNaturally();
                }
            }, 80L);
        }
    }

    @EventHandler
    public void onPVP(EntityDamageByEntityEvent event) {
        if (!game.isGameRunning() || game.getState() != GameState.RUNNING) {
            return;
        }

        if (game.getPvpStartsInSeconds() > 0) {
            if (event.getDamager() instanceof Player && event.getEntity() instanceof Player) {
                event.setCancelled(true);
            }
        }
    }

    private void handleAutoCookOre(BlockBreakEvent event, Block block, Player player, ItemStack tool) {
        Collection<ItemStack> drops = block.getDrops(tool);
        Material cookedMaterial = ORE_COOKED.get(block.getType());

        event.setCancelled(true);

        for (ItemStack drop : drops) {
            ItemStack cooked = new ItemStack(cookedMaterial, drop.getAmount());
            block.getWorld().dropItemNaturally(block.getLocation(), cooked);
        }

        int xp = 0;
        if (tool.getEnchantmentLevel(Enchantment.FORTUNE) >= 1) {
            xp = new Random().nextInt(3) + 1;
        } else {
            xp = 1;
        }
        block.getWorld().spawn(block.getLocation(), org.bukkit.entity.ExperienceOrb.class).setExperience(xp);
    }

    private void breakVein(Block startBlock, Player player) {
        Material oreMaterial = startBlock.getType();
        Set<Block> vein = new HashSet<>();
        Queue<Block> queue = new LinkedList<>();

        queue.add(startBlock);
        vein.add(startBlock);

        while (!queue.isEmpty()) {
            Block current = queue.poll();

            Block[] neighbors = {
                    current.getRelative(1, 0, 0),
                    current.getRelative(-1, 0, 0),
                    current.getRelative(0, 1, 0),
                    current.getRelative(0, -1, 0),
                    current.getRelative(0, 0, 1),
                    current.getRelative(0, 0, -1)
            };

            for (Block neighbor : neighbors) {
                if (!vein.contains(neighbor) && neighbor.getType() == oreMaterial) {
                    vein.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        ItemStack tool = player.getInventory().getItemInMainHand();
        for (Block block : vein) {
            if (block != startBlock) {
                block.breakNaturally(tool);
            }
        }
    }

    private void breakTree(Block startBlock, Player player) {
        Material logMaterial = startBlock.getType();
        Set<Block> tree = new HashSet<>();
        Queue<Block> queue = new LinkedList<>();

        queue.add(startBlock);
        tree.add(startBlock);

        while (!queue.isEmpty()) {
            Block current = queue.poll();

            Block[] neighbors = {
                    current.getRelative(1, 0, 0),
                    current.getRelative(-1, 0, 0),
                    current.getRelative(0, 1, 0),
                    current.getRelative(0, -1, 0),
                    current.getRelative(0, 0, 1),
                    current.getRelative(0, 0, -1)
            };

            for (Block neighbor : neighbors) {
                if (!tree.contains(neighbor) && LOG_BLOCKS.contains(neighbor.getType())) {
                    tree.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        // Break all logs in the tree (except the one already being broken)
        ItemStack tool = player.getInventory().getItemInMainHand();
        for (Block block : tree) {
            if (block != startBlock) {
                block.breakNaturally(tool);
            }
        }
    }

    private void applyToolEnchantments(ItemStack tool) {
        if (tool == null || tool.getType() == Material.AIR) return;

        if (tool.getEnchantmentLevel(Enchantment.UNBREAKING) < 2) {
            tool.addUnsafeEnchantment(Enchantment.UNBREAKING, 2);
        }

        if (tool.getEnchantmentLevel(Enchantment.EFFICIENCY) < 3) {
            tool.addUnsafeEnchantment(Enchantment.EFFICIENCY, 3);
        }
    }

    private Material getCookedMobDrop(Material material) {
        return switch (material) {
            case BEEF -> Material.COOKED_BEEF;
            case PORKCHOP -> Material.COOKED_PORKCHOP;
            case CHICKEN -> Material.COOKED_CHICKEN;
            case RABBIT -> Material.COOKED_RABBIT;
            case MUTTON -> Material.COOKED_MUTTON;
            case SALMON -> Material.COOKED_SALMON;
            case COD -> Material.COOKED_COD;
            default -> null;
        };
    }
}