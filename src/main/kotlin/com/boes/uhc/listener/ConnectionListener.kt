package com.boes.uhc.listener

import com.boes.uhc.game.Game
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.plugin.Plugin

class ConnectionListener(private val plugin: Plugin, private val game: Game) : Listener {

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val player = event.player
        plugin.server.scheduler.runTask(plugin, Runnable { welcome(player) })
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        game.onQuit(event.player)
    }

    private fun welcome(player: Player) {
        if (!player.isOnline) return
        if (game.consumePendingRestore(player)) return
        if (!game.isActive) return
        if (game.onJoin(player)) return
        game.addLateSpectator(player)
    }
}
