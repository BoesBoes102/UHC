package com.boes.uhc.recipe

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack

class RecipeBookMenuHolder(val recipes: List<CraftingRecipe>) : InventoryHolder {
    private lateinit var backing: Inventory
    var page: Int = 0

    override fun getInventory(): Inventory = backing

    fun attach(inventory: Inventory) {
        backing = inventory
    }
}

object RecipeBookMenu {

    private const val SIZE = 54
    private val GRID_SLOTS = listOf(10, 11, 12, 19, 20, 21, 28, 29, 30)
    private const val ARROW_SLOT = 23
    private const val RESULT_SLOT = 25
    private const val NAME_SLOT = 40
    private const val PAGE_INDICATOR_SLOT = 49
    private const val PREVIOUS_SLOT = 45
    private const val NEXT_SLOT = 53

    private val TITLE: Component = Component.text("Custom Recipes", NamedTextColor.DARK_GRAY, TextDecoration.BOLD)

    fun open(player: Player, recipes: List<CraftingRecipe>) {
        val holder = RecipeBookMenuHolder(recipes)
        val inventory = Bukkit.createInventory(holder, SIZE, TITLE)
        holder.attach(inventory)
        render(holder)
        player.openInventory(inventory)
    }

    fun isMenu(inventory: Inventory?): Boolean = inventory?.holder is RecipeBookMenuHolder

    fun handleClick(inventory: Inventory, slot: Int) {
        val holder = inventory.holder as? RecipeBookMenuHolder ?: return
        when (slot) {
            PREVIOUS_SLOT -> if (holder.page > 0) holder.page--
            NEXT_SLOT -> if (holder.page < holder.recipes.lastIndex) holder.page++
            else -> return
        }
        render(holder)
    }

    private fun render(holder: RecipeBookMenuHolder) {
        val inventory = holder.inventory
        val filler = filler()
        for (slot in 0 until SIZE) inventory.setItem(slot, filler)

        val recipe = holder.recipes.getOrNull(holder.page)
        if (recipe == null) {
            inventory.setItem(RESULT_SLOT, noRecipes())
        } else {
            GRID_SLOTS.forEachIndexed { index, slot ->
                inventory.setItem(slot, recipe.grid.getOrNull(index)?.clone())
            }
            inventory.setItem(ARROW_SLOT, arrowIcon())
            inventory.setItem(RESULT_SLOT, resultIcon(recipe))
            inventory.setItem(NAME_SLOT, nameIcon(recipe))
        }

        inventory.setItem(PAGE_INDICATOR_SLOT, pageIndicator(holder))
        if (holder.page > 0) inventory.setItem(PREVIOUS_SLOT, previousIcon())
        if (holder.page < holder.recipes.lastIndex) inventory.setItem(NEXT_SLOT, nextIcon())
    }

    private fun filler(): ItemStack = ItemStack(Material.GRAY_STAINED_GLASS_PANE).apply {
        editMeta { it.displayName(Component.empty()) }
    }

    private fun arrowIcon(): ItemStack = ItemStack(Material.ARROW).apply {
        editMeta { it.displayName(Component.empty()) }
    }

    private fun resultIcon(recipe: CraftingRecipe): ItemStack = recipe.result.clone().apply {
        editMeta { meta ->
            val lore = meta.lore()?.toMutableList() ?: mutableListOf()
            lore += Component.empty()
            lore += Component.text("Crafting result", NamedTextColor.YELLOW).decoration(TextDecoration.ITALIC, false)
            meta.lore(lore)
        }
    }

    private fun nameIcon(recipe: CraftingRecipe): ItemStack = ItemStack(Material.KNOWLEDGE_BOOK).apply {
        editMeta { meta ->
            meta.displayName(
                Component.text(recipe.name, NamedTextColor.GOLD, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false)
            )
        }
    }

    private fun noRecipes(): ItemStack = ItemStack(Material.BARRIER).apply {
        editMeta { meta ->
            meta.displayName(
                Component.text("No recipes available", NamedTextColor.RED)
                    .decoration(TextDecoration.ITALIC, false)
            )
        }
    }

    private fun pageIndicator(holder: RecipeBookMenuHolder): ItemStack = ItemStack(Material.PAPER).apply {
        editMeta { meta ->
            val total = holder.recipes.size.coerceAtLeast(1)
            meta.displayName(
                Component.text("Page ${holder.page + 1} / $total", NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false)
            )
        }
    }

    private fun previousIcon(): ItemStack = ItemStack(Material.ARROW).apply {
        editMeta { meta ->
            meta.displayName(
                Component.text("Previous page", NamedTextColor.YELLOW)
                    .decoration(TextDecoration.ITALIC, false)
            )
        }
    }

    private fun nextIcon(): ItemStack = ItemStack(Material.ARROW).apply {
        editMeta { meta ->
            meta.displayName(
                Component.text("Next page", NamedTextColor.YELLOW)
                    .decoration(TextDecoration.ITALIC, false)
            )
        }
    }
}
