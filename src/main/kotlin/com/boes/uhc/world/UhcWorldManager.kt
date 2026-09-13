package com.boes.uhc.world

import com.boes.uhc.config.UHCConfig
import org.bukkit.Bukkit
import org.bukkit.Difficulty
import org.bukkit.GameRules
import org.bukkit.World
import org.bukkit.WorldCreator
import org.bukkit.plugin.Plugin
import java.io.File
import java.util.concurrent.ThreadLocalRandom

class UhcWorldManager(private val plugin: Plugin, private val config: UHCConfig) {

    private companion object {
        const val DELETE_ATTEMPTS = 5
        const val DELETE_RETRY_TICKS = 40L
    }

    private val pregenerator = WorldPregenerator(plugin)

    var worldName: String = config.worldName
        private set

    val world: World? get() = Bukkit.getWorld(worldName)

    val ready: Boolean get() = world != null && !pregenerator.running

    fun prepare() {
        purgeLeftovers()
        plugin.logger.info("Deleting any existing UHC world before preloading a fresh one")
        reset()
    }

    fun reset() {
        pregenerator.cancel()

        val current = world
        val folder = current?.worldFolder?.absoluteFile ?: worldFolder(worldName)
        if (current != null) {
            evacuate(current)
            if (!Bukkit.unloadWorld(current, false)) {
                plugin.logger.warning("Could not unload '$worldName', keeping the current world")
                return
            }
        }

        deleteThenRecreate(folder, attempt = 1)
    }

    fun shutdown() {
        pregenerator.cancel()
    }

    private fun deleteThenRecreate(folder: File, attempt: Int) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, Runnable {
            val deleted = !folder.exists() || (folder.deleteRecursively() && !folder.exists())
            Bukkit.getScheduler().runTask(plugin, Runnable {
                when {
                    deleted -> createFreshWorld()

                    attempt < DELETE_ATTEMPTS -> {
                        plugin.logger.info("'${folder.name}' is still in use, retrying the delete")
                        Bukkit.getScheduler().runTaskLater(
                            plugin,
                            Runnable { deleteThenRecreate(folder, attempt + 1) },
                            DELETE_RETRY_TICKS,
                        )
                    }

                    else -> {
                        plugin.logger.severe(
                            "Could not fully delete '${folder.name}'; a fresh world was not generated"
                        )
                    }
                }
            })
        })
    }

    private fun createFreshWorld() {
        val seed = ThreadLocalRandom.current().nextLong()
        val world = loadWorld(seed) ?: return

        if (world.seed != seed) {
            plugin.logger.severe(
                "UHC world '$worldName' reused seed ${world.seed}; expected the fresh seed $seed"
            )
            evacuate(world)
            Bukkit.unloadWorld(world, false)
            return
        }

        plugin.logger.info("Generated UHC world '$worldName' with seed $seed")

        if (config.pregenerate) {
            pregenerator.start(
                world = world,
                radiusBlocks = (config.initialBorderSize / 2).toInt(),
                chunksPerTick = config.pregenerateChunksPerTick,
                onComplete = { plugin.logger.info("UHC world '$worldName' is ready") },
            )
        }
    }

    private fun loadWorld(seed: Long?): World? {
        val creator = WorldCreator(worldName).environment(World.Environment.NORMAL)
        if (seed != null) creator.seed(seed)

        val created = creator.createWorld()
        if (created == null) {
            plugin.logger.severe("Failed to create UHC world '$worldName'")
            return null
        }

        applyWorldSettings(created)
        return created
    }

    private fun applyWorldSettings(world: World) {
        world.difficulty = Difficulty.HARD
        world.setGameRule(GameRules.NATURAL_HEALTH_REGENERATION, true)
        world.setGameRule(GameRules.SHOW_ADVANCEMENT_MESSAGES, false)
        world.setGameRule(GameRules.SPAWN_PHANTOMS, false)
        world.setGameRule(GameRules.RESPAWN_RADIUS, 0)
        world.setGameRule(GameRules.KEEP_INVENTORY, false)

        val border = world.worldBorder
        border.setCenter(0.0, 0.0)
        border.size = config.initialBorderSize
        border.warningDistance = config.borderWarningDistance
        border.damageAmount = config.borderDamageAmount
    }

    private fun evacuate(world: World) {
        val fallback = Bukkit.getWorlds().firstOrNull { it != world } ?: return
        world.players.forEach { it.teleport(fallback.spawnLocation) }
    }

    private fun purgeLeftovers() {
        val leftovers = leftoverFolders()
        if (leftovers.isEmpty()) return

        Bukkit.getScheduler().runTaskAsynchronously(plugin, Runnable {
            leftovers.forEach { folder ->
                if (folder.deleteRecursively()) {
                    plugin.logger.info("Removed leftover UHC world '${folder.name}'")
                } else {
                    plugin.logger.warning("Could not remove leftover UHC world '${folder.name}'")
                }
            }
        })
    }

    private fun leftoverFolders(): List<File> {
        val pattern = Regex("^${Regex.escape(config.worldName)}_\\d+$")
        val loaded = Bukkit.getWorlds().map { it.name }.toSet()
        return worldContainer().listFiles()
            ?.filter { it.isDirectory && it.name != worldName && it.name !in loaded && pattern.matches(it.name) }
            ?: emptyList()
    }

    private fun worldContainer(): File =
        Bukkit.getWorlds().firstOrNull()?.worldFolder?.absoluteFile?.parentFile ?: Bukkit.getWorldContainer().absoluteFile

    private fun worldFolder(name: String): File = File(worldContainer(), name)
}
