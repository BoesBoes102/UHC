package com.boes.uhc.listener

import com.boes.uhc.game.Game
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent

class CombatListener(private val game: Game) : Listener {

    @EventHandler(ignoreCancelled = true)
    fun onPlayerDamage(event: EntityDamageByEntityEvent) {
        if (!game.isActive || !game.grace.active) return

        val victim = event.entity as? Player ?: return
        val attacker = resolveAttacker(event.damager) ?: return
        if (attacker == victim) return
        if (!game.isCompetitor(victim) || !game.isCompetitor(attacker)) return

        event.isCancelled = true
        attacker.sendActionBar(Component.text("PvP is still disabled.", NamedTextColor.RED))
    }

    private fun resolveAttacker(damager: Entity): Player? = when (damager) {
        is Player -> damager
        is Projectile -> damager.shooter as? Player
        else -> null
    }
}
