package com.boes.uhc.world

import com.boes.uhc.util.Tasks
import org.bukkit.World
import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitTask

class WorldPregenerator(private val plugin: Plugin) {

    private val tasks = Tasks(plugin)
    private var task: BukkitTask? = null
    var running: Boolean = false
        private set

    fun start(world: World, radiusBlocks: Int, chunksPerTick: Int, onComplete: () -> Unit) {
        cancel()

        val chunkRadius = (radiusBlocks / 16) + 1
        val coordinates = chunkCoordinates(chunkRadius).iterator()
        val total = ((chunkRadius * 2) + 1).let { it * it }
        var requested = 0
        var completed = 0
        var inFlight = 0
        var lastLoggedPercent = -1

        running = true
        plugin.logger.info("Pre-generating $total chunks for ${world.name}")

        task = tasks.timer(1L, 1L) {
            while (inFlight < chunksPerTick && coordinates.hasNext()) {
                val (x, z) = coordinates.next()
                requested++
                inFlight++
                world.getChunkAtAsync(x, z, true) {
                    inFlight--
                    completed++
                }
            }

            val percent = completed * 100 / total
            if (percent >= lastLoggedPercent + 10) {
                lastLoggedPercent = percent
                plugin.logger.info("Pre-generation ${world.name}: $percent% ($completed/$total)")
            }

            if (requested >= total && inFlight == 0) {
                running = false
                tasks.cancelAll()
                task = null
                plugin.logger.info("Pre-generation complete for ${world.name}")
                onComplete()
            }
        }
    }

    fun cancel() {
        tasks.cancelAll()
        task = null
        running = false
    }

    private fun chunkCoordinates(chunkRadius: Int): Sequence<Pair<Int, Int>> = sequence {
        for (x in -chunkRadius..chunkRadius) {
            for (z in -chunkRadius..chunkRadius) {
                yield(x to z)
            }
        }
    }
}
