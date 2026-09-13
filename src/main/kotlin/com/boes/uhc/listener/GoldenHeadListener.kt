package com.boes.uhc.listener

import com.boes.uhc.game.Game
import com.boes.uhc.modifier.Modifier
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.PrepareItemCraftEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot

class GoldenHeadListener(private val game: Game) : Listener {

    @EventHandler(ignoreCancelled = true)
    fun onInteract(event: PlayerInteractEvent) {
        if (!game.isActive || !game.config.isEnabled(Modifier.GOLDEN_HEADS)) return
        if (event.hand != EquipmentSlot.HAND || !event.action.isRightClick) return

        val item = event.item ?: return
        if (!game.goldenHead.isGoldenHead(item)) return

        event.isCancelled = true
        item.amount -= 1
        game.goldenHead.eat(event.player)
    }

    @EventHandler
    fun onPrepareCraft(event: PrepareItemCraftEvent) {
        if (!game.isActive || !game.config.isEnabled(Modifier.GOLDEN_HEADS)) return

        val matrix = event.inventory.matrix
        if (matrix.size != 9) return

        val victimHead = matrix[4]
        if (!game.goldenHead.isVictimHead(victimHead)) return

        val isRing = matrix.indices.all { index ->
            index == 4 || matrix[index]?.type == Material.GOLD_INGOT
        }
        if (!isRing) return

        event.inventory.result = game.goldenHead.createFromVictimHead(victimHead!!)
    }
}
