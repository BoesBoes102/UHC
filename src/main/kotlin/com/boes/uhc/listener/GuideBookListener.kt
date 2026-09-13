package com.boes.uhc.listener

import com.boes.uhc.game.Game
import com.boes.uhc.item.GuideBook
import com.boes.uhc.item.GuideBooks
import com.boes.uhc.recipe.RecipeBookMenu
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.Inventory

class GuideBookListener(private val game: Game, private val guideBooks: GuideBooks) : Listener {

    @EventHandler(priority = EventPriority.LOW)
    fun onInteract(event: PlayerInteractEvent) {
        if (event.hand != EquipmentSlot.HAND || !event.action.isRightClick) return

        val item = event.item ?: return
        if (guideBooks.bookOf(item) != GuideBook.RECIPES) return

        event.isCancelled = true
        RecipeBookMenu.open(event.player, game.customRecipes.all)
    }

    @EventHandler
    fun onClick(event: InventoryClickEvent) {
        val inventory: Inventory = event.view.topInventory
        if (!RecipeBookMenu.isMenu(inventory)) return

        event.isCancelled = true
        RecipeBookMenu.handleClick(inventory, event.slot)
    }

    @EventHandler
    fun onDrag(event: InventoryDragEvent) {
        if (RecipeBookMenu.isMenu(event.view.topInventory)) event.isCancelled = true
    }
}
