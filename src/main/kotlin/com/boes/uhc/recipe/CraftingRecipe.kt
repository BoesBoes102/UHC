package com.boes.uhc.recipe

import org.bukkit.inventory.ItemStack

class CraftingRecipe(
    val name: String,
    val grid: List<ItemStack?>,
    val result: ItemStack,
) {
    init {
        require(grid.size == 9) { "grid must have exactly 9 entries for a 3x3 crafting matrix" }
    }
}
