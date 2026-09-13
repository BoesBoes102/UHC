package com.boes.uhc.listener

import com.boes.uhc.game.Game
import com.boes.uhc.game.GamePhase
import com.boes.uhc.modifier.BlockMaterials
import com.boes.uhc.modifier.ChainBreaker
import com.boes.uhc.modifier.Modifier
import com.boes.uhc.modifier.ToolUpgrades
import com.boes.uhc.modifier.ToolWear
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.data.type.Leaves
import org.bukkit.entity.ExperienceOrb
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.LeavesDecayEvent
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.Plugin
import java.util.concurrent.ThreadLocalRandom

class ModifierListener(private val plugin: Plugin, private val game: Game) : Listener {

    private val maxVeinSize = 128
    private val maxTreeSize = 512
    private val maxLeafDecaySize = 4096
    private val fastLeafDecayDelay = 10L
    private val appleDropChance = 0.35

    @EventHandler(ignoreCancelled = true)
    fun onBlockBreak(event: BlockBreakEvent) {
        if (!isRunningFor(event.player)) return

        val block = event.block
        val brokenType = block.type
        val tool = event.player.inventory.itemInMainHand

        if (game.config.isEnabled(Modifier.SHARPENED_TOOLS)) ToolUpgrades.apply(tool)

        if (block.blockData is Leaves) {
            event.isCancelled = true
            harvestLeaf(block, tool)
            ToolWear.damage(tool, 1)
            return
        }

        val chain = resolveChain(block, brokenType)
        val smelting = game.config.isEnabled(Modifier.AUTO_SMELT_ORES) && BlockMaterials.isOre(brokenType)

        if (chain.isEmpty() && !smelting) {
            return
        }

        event.isCancelled = true
        val targets = chain.ifEmpty { listOf(block) }
        val leaves = if (BlockMaterials.isLog(brokenType) && game.config.isEnabled(Modifier.TREE_CAPITATOR)) {
            collectTreeLeaves(targets)
        } else {
            emptyList()
        }
        targets.forEach { harvest(it, tool, smelting) }
        ToolWear.damage(tool, targets.size)
        scheduleFastLeafDecay(leaves)
    }

    @EventHandler(ignoreCancelled = true)
    fun onLeavesDecay(event: LeavesDecayEvent) {
        if (!game.isActive || game.phase != GamePhase.RUNNING) return
        if (event.block.world != game.world) return

        event.isCancelled = true
        harvestLeaf(event.block)
    }

    @EventHandler(ignoreCancelled = true)
    fun onCraftItem(event: CraftItemEvent) {
        val player = event.whoClicked as? Player ?: return
        if (!isRunningFor(player)) return
        if (!game.config.isEnabled(Modifier.SHARPENED_TOOLS)) return

        ToolUpgrades.apply(event.currentItem)
    }

    @EventHandler(ignoreCancelled = true)
    fun onEntityDeath(event: EntityDeathEvent) {
        if (!game.isActive || game.phase != GamePhase.RUNNING) return
        if (event.entity.world != game.world) return
        if (!game.config.isEnabled(Modifier.AUTO_COOK_DROPS)) return

        val cooked = event.drops.map { drop ->
            BlockMaterials.cooked(drop.type)?.let { ItemStack(it, drop.amount) } ?: drop
        }
        event.drops.clear()
        event.drops.addAll(cooked)
    }

    private fun resolveChain(block: Block, brokenType: Material): List<Block> = when {
        BlockMaterials.isOre(brokenType) && game.config.isEnabled(Modifier.VEIN_MINER) ->
            ChainBreaker.collect(block, maxVeinSize) { it.type == brokenType }

        BlockMaterials.isLog(brokenType) && game.config.isEnabled(Modifier.TREE_CAPITATOR) ->
            ChainBreaker.collect(block, maxTreeSize) { BlockMaterials.isLog(it.type) }

        else -> emptyList()
    }

    private fun harvest(block: Block, tool: ItemStack, smelting: Boolean) {
        val world = block.world
        val location = block.location.toCenterLocation()
        val drops = block.getDrops(tool)
        val experience = BlockMaterials.experienceFor(block.type)

        block.type = Material.AIR

        drops.forEach { drop ->
            val smelted = if (smelting) BlockMaterials.smelted(drop.type) else null
            world.dropItemNaturally(location, smelted?.let { ItemStack(it, drop.amount) } ?: drop)
        }

        if (experience == null) return
        val amount = ThreadLocalRandom.current().nextInt(experience.first, experience.last + 1)
        if (amount > 0) world.spawn(location, ExperienceOrb::class.java).experience = amount
    }

    private fun harvestLeaf(block: Block, tool: ItemStack? = null) {
        val world = block.world
        val location = block.location.toCenterLocation()
        val leafType = block.type
        val drops = (if (tool == null) block.getDrops() else block.getDrops(tool))
            .filterNot { it.type == Material.APPLE }

        block.type = Material.AIR

        drops.forEach { world.dropItemNaturally(location, it) }
        if (canDropApples(leafType) && ThreadLocalRandom.current().nextDouble() < appleDropChance) {
            world.dropItemNaturally(location, ItemStack(Material.APPLE))
        }
    }

    private fun canDropApples(material: Material): Boolean =
        material == Material.OAK_LEAVES || material == Material.DARK_OAK_LEAVES

    private fun collectTreeLeaves(logs: List<Block>): List<Block> {
        val leafSeeds = logs.flatMap { log ->
            (-1..1).flatMap { x ->
                (-1..1).flatMap { y ->
                    (-1..1).mapNotNull { z ->
                        if (x == 0 && y == 0 && z == 0) null else log.getRelative(x, y, z)
                    }
                }
            }
        }
        return ChainBreaker.collect(leafSeeds, maxLeafDecaySize) { it.blockData is Leaves }
    }

    private fun scheduleFastLeafDecay(leaves: List<Block>) {
        if (leaves.isEmpty()) return

        plugin.server.scheduler.runTaskLater(plugin, Runnable {
            if (!game.isActive || game.phase != GamePhase.RUNNING) return@Runnable
            leaves.forEach { block ->
                val data = block.blockData as? Leaves ?: return@forEach
                if (!data.isPersistent && data.distance == data.maximumDistance) harvestLeaf(block)
            }
        }, fastLeafDecayDelay)
    }

    private fun isRunningFor(player: Player): Boolean =
        game.isActive && game.phase == GamePhase.RUNNING && player.world == game.world && game.isCompetitor(player)
}
