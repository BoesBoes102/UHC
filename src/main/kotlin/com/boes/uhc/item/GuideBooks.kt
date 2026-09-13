package com.boes.uhc.item

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.Plugin

enum class GuideBook {
    RECIPES,
}

class GuideBooks(plugin: Plugin) {

    private val key = NamespacedKey(plugin, "guide_book")

    fun create(book: GuideBook): ItemStack = when (book) {
        GuideBook.RECIPES -> recipeBook()
    }

    fun bookOf(item: ItemStack?): GuideBook? {
        val meta = item?.itemMeta ?: return null
        val stored = meta.persistentDataContainer.get(key, PersistentDataType.STRING) ?: return null
        return runCatching { GuideBook.valueOf(stored) }.getOrNull()
    }

    private fun recipeBook(): ItemStack = ItemStack(Material.BOOK).apply {
        editMeta { meta ->
            meta.displayName(
                Component.text("Recipe Book", NamedTextColor.AQUA, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false)
            )
            meta.lore(
                listOf(
                    Component.text("Right click to view the custom recipes.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
                )
            )
            meta.persistentDataContainer.set(key, PersistentDataType.STRING, GuideBook.RECIPES.name)
        }
    }
}
