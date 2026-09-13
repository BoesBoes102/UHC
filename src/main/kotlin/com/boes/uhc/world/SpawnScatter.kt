package com.boes.uhc.world

import com.boes.uhc.config.UHCConfig
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.plugin.Plugin
import java.util.concurrent.ThreadLocalRandom
import kotlin.math.cos
import kotlin.math.sin

class SpawnScatter(private val plugin: Plugin, private val config: UHCConfig) {

    private val unsafeGround = setOf(
        Material.MAGMA_BLOCK,
        Material.CACTUS,
        Material.FIRE,
        Material.SOUL_FIRE,
        Material.POWDER_SNOW,
    )

    fun scatter(world: World, amount: Int, onComplete: (List<Location>) -> Unit) {
        resolveNext(world, amount, mutableListOf(), onComplete)
    }

    private fun resolveNext(
        world: World,
        amount: Int,
        found: MutableList<Location>,
        onComplete: (List<Location>) -> Unit,
    ) {
        if (found.size >= amount) {
            onComplete(found)
            return
        }
        attempt(world, found, config.scatterAttempts, null) { location ->
            found += location
            plugin.server.scheduler.runTask(plugin, Runnable { resolveNext(world, amount, found, onComplete) })
        }
    }

    private fun attempt(
        world: World,
        taken: List<Location>,
        attemptsLeft: Int,
        fallback: Location?,
        onFound: (Location) -> Unit,
    ) {
        val (x, z) = randomRingPoint()
        world.getChunkAtAsync(x shr 4, z shr 4, true) {
            val ground = world.getHighestBlockAt(x, z)
            val spawn = ground.location.toCenterLocation().add(0.0, 1.0, 0.0)
            val acceptable = isSafe(ground) && isSpacedOut(spawn, taken)

            when {
                acceptable -> onFound(spawn)
                attemptsLeft > 1 -> attempt(world, taken, attemptsLeft - 1, fallback ?: spawn, onFound)
                else -> onFound(fallback ?: spawn)
            }
        }
    }

    private fun randomRingPoint(): Pair<Int, Int> {
        val random = ThreadLocalRandom.current()
        val borderRadius = config.initialBorderSize / 2.0
        val inner = borderRadius * config.ringInnerPercent
        val outer = (borderRadius * config.ringOuterPercent).coerceAtLeast(inner + 1.0)
        val radius = random.nextDouble(inner, outer)
        val angle = random.nextDouble(0.0, Math.PI * 2)
        return (cos(angle) * radius).toInt() to (sin(angle) * radius).toInt()
    }

    private fun isSpacedOut(candidate: Location, taken: List<Location>): Boolean {
        val minimum = config.scatterMinimumDistance
        return taken.none { it.distanceSquared(candidate) < minimum * minimum }
    }

    private fun isSafe(ground: Block): Boolean = when {
        ground.isLiquid -> false
        ground.type in unsafeGround -> false
        ground.y <= ground.world.minHeight -> false
        else -> ground.type.isSolid
    }
}
