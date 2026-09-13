package com.boes.uhc.game

import com.boes.uhc.config.UHCConfig
import com.boes.uhc.util.Text
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitTask
import org.bukkit.util.Vector
import java.util.UUID

class RejoinTracker(
    private val plugin: Plugin,
    private val config: UHCConfig,
    private val game: Game,
) {

    private val pending = mutableMapOf<UUID, BukkitTask>()

    fun onQuit(participant: Participant, player: Player) {
        if (!participant.isCompetitor || !participant.alive) return

        participant.disconnectLocation = player.location.clone()
        participant.disconnectInventory = player.inventory.contents.filterNotNull().map { it.clone() }

        game.announce(
            Text.message(
                Component.text(participant.name, NamedTextColor.RED)
                    .append(Component.text(" disconnected and has ", NamedTextColor.GRAY))
                    .append(Component.text(config.rejoinGraceSeconds.toString() + "s", NamedTextColor.WHITE))
                    .append(Component.text(" to come back.", NamedTextColor.GRAY))
            )
        )

        pending[participant.uuid] = plugin.server.scheduler.runTaskLater(
            plugin,
            Runnable { timeOut(participant) },
            config.rejoinGraceSeconds * 20L,
        )
    }

    fun onJoin(participant: Participant) {
        val task = pending.remove(participant.uuid) ?: return
        task.cancel()
        game.announce(
            Text.message(
                Component.text(participant.name, NamedTextColor.GREEN)
                    .append(Component.text(" reconnected in time and is still in the game.", NamedTextColor.GRAY))
            )
        )
    }

    fun cancelAll() {
        pending.values.forEach { it.cancel() }
        pending.clear()
    }

    private fun timeOut(participant: Participant) {
        pending.remove(participant.uuid)
        if (!participant.alive) return

        dropLoot(participant)
        game.eliminate(
            participant,
            participant.disconnectLocation,
            Text.message(
                Component.text(participant.name, NamedTextColor.RED)
                    .append(Component.text(" did not reconnect and was eliminated.", NamedTextColor.RED))
            ),
        )
        participant.disconnectInventory = emptyList()
    }

    private fun dropLoot(participant: Participant) {
        val location = participant.disconnectLocation ?: return
        val world = location.world ?: return
        participant.disconnectInventory.forEach {
            world.dropItemNaturally(location, it).velocity = Vector(0.0, 0.1, 0.0)
        }
    }
}
