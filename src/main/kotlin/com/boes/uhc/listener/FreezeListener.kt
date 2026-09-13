package com.boes.uhc.listener

import com.boes.uhc.game.Game
import com.boes.uhc.game.MovementLock
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.FoodLevelChangeEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerMoveEvent

class FreezeListener(private val game: Game) : Listener {

    @EventHandler(ignoreCancelled = true)
    fun onMove(event: PlayerMoveEvent) {
        val lock = game.phase.movementLock
        if (lock == MovementLock.NONE) return
        if (!game.isCompetitor(event.player)) return

        val from = event.from
        val to = event.to

        when (lock) {
            MovementLock.TOTAL -> event.setTo(from)
            MovementLock.POSITION -> {
                if (from.x == to.x && from.z == to.z) return
                event.setTo(Location(to.world, from.x, to.y, from.z, to.yaw, to.pitch))
            }
            MovementLock.NONE -> Unit
        }
    }

    @EventHandler(ignoreCancelled = true)
    fun onInteract(event: PlayerInteractEvent) {
        if (game.guideBooks.bookOf(event.item) != null) return
        if (isLocked(event.player)) event.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        if (isLocked(event.player)) event.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true)
    fun onPlace(event: BlockPlaceEvent) {
        if (isLocked(event.player)) event.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true)
    fun onDrop(event: PlayerDropItemEvent) {
        if (isLocked(event.player)) event.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true)
    fun onDamage(event: EntityDamageEvent) {
        val player = event.entity as? Player ?: return
        if (isLocked(player)) event.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true)
    fun onHunger(event: FoodLevelChangeEvent) {
        val player = event.entity as? Player ?: return
        if (isLocked(player)) event.isCancelled = true
    }

    private fun isLocked(player: Player): Boolean =
        game.phase.blocksWorldInteraction && game.isCompetitor(player)
}
