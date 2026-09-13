package com.boes.uhc.listener

import com.boes.uhc.game.Game
import com.boes.uhc.game.PlayerReset
import com.boes.uhc.modifier.Modifier
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.attribute.Attribute
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerRespawnEvent
import org.bukkit.plugin.Plugin

class DeathListener(private val plugin: Plugin, private val game: Game) : Listener {

    @EventHandler
    fun onDeath(event: PlayerDeathEvent) {
        val player = event.entity
        val participant = game.participants[player] ?: return
        if (!game.isActive || !participant.isCompetitor || !participant.alive) return

        val message = (event.deathMessage() ?: Component.text(player.name + " died"))
            .colorIfAbsent(NamedTextColor.RED)
        event.deathMessage(null)

        val deathLocation = player.location.clone()
        participant.deathLocation = deathLocation

        rewardKiller(player)
        game.eliminate(participant, deathLocation, message)

        plugin.server.scheduler.runTask(plugin, Runnable {
            if (player.isOnline && player.isDead) player.spigot().respawn()
        })
    }

    @EventHandler
    fun onRespawn(event: PlayerRespawnEvent) {
        val player = event.player
        val participant = game.participants[player] ?: return
        if (participant.alive) return

        participant.deathLocation?.let { event.respawnLocation = it }
        plugin.server.scheduler.runTask(plugin, Runnable {
            if (!player.isOnline) return@Runnable
            PlayerReset.toSpectator(player)
            participant.deathLocation?.let { player.teleport(it) }
        })
    }

    private fun rewardKiller(victim: Player) {
        if (!game.config.isEnabled(Modifier.GOLDEN_HEADS)) return
        val killer = victim.killer ?: return
        if (killer == victim) return

        game.participants[killer]?.let { it.kills++ }

        killer.health = killer.getAttribute(Attribute.MAX_HEALTH)?.value ?: killer.health

        val head = game.goldenHead.createVictimHead(victim)
        killer.inventory.addItem(head).values.forEach {
            killer.world.dropItemNaturally(killer.location, it)
        }
    }
}
