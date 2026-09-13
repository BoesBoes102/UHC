package com.boes.uhc.listener

import com.boes.uhc.game.Game
import com.boes.uhc.game.GamePhase
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerExpChangeEvent
import kotlin.math.roundToInt

class ExperienceListener(private val game: Game) : Listener {

    @EventHandler
    fun onPlayerExpChange(event: PlayerExpChangeEvent) {
        if (!game.isActive || game.phase != GamePhase.RUNNING) return
        if (event.player.world != game.world || !game.isCompetitor(event.player)) return
        if (event.amount <= 0) return

        event.amount = (event.amount * XP_MULTIPLIER).roundToInt()
    }

    private companion object {
        const val XP_MULTIPLIER = 1.5
    }
}
