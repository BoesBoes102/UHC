package com.boes.uhc.listener

import com.boes.uhc.game.Game
import com.boes.uhc.game.GamePhase
import com.boes.uhc.kit.KitMenu
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.plugin.Plugin

class KitMenuListener(private val plugin: Plugin, private val game: Game) : Listener {

    @EventHandler
    fun onClick(event: InventoryClickEvent) {
        if (!KitMenu.isMenu(event.view.topInventory)) return
        event.isCancelled = true

        if (event.clickedInventory !== event.view.topInventory) return
        val player = event.whoClicked as? Player ?: return
        val kit = KitMenu.kitAt(event.slot) ?: return
        val participant = game.participants[player] ?: return

        if (participant.selectedKit == kit) return
        participant.selectedKit = kit
        KitMenu.refresh(player, kit)
        player.playSound(player.location, Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1.6f)
        player.sendActionBar(
            Component.text("Selected the ", NamedTextColor.GRAY)
                .append(Component.text(kit.displayName, kit.color))
                .append(Component.text(" kit", NamedTextColor.GRAY))
        )
    }

    @EventHandler
    fun onDrag(event: InventoryDragEvent) {
        if (KitMenu.isMenu(event.view.topInventory)) event.isCancelled = true
    }

    @EventHandler
    fun onClose(event: InventoryCloseEvent) {
        if (game.phase != GamePhase.KIT_SELECTION) return
        if (!KitMenu.isMenu(event.inventory)) return
        val player = event.player as? Player ?: return
        if (!game.isCompetitor(player)) return

        plugin.server.scheduler.runTask(plugin, Runnable {
            if (game.phase != GamePhase.KIT_SELECTION || !player.isOnline) return@Runnable
            KitMenu.open(player, game.participants[player]?.selectedKit)
        })
    }
}
