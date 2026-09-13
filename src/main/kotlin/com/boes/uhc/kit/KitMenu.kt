package com.boes.uhc.kit

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack

class KitMenuHolder : InventoryHolder {
    private lateinit var backing: Inventory

    override fun getInventory(): Inventory = backing

    fun attach(inventory: Inventory) {
        backing = inventory
    }
}

object KitMenu {

    private const val SIZE = 27
    private const val FIRST_SLOT = 10
    private const val SLOT_STRIDE = 2

    private val TITLE: Component = Component.text("Choose your kit", NamedTextColor.DARK_GRAY, TextDecoration.BOLD)

    fun open(player: Player, selected: Kit?) {
        val holder = KitMenuHolder()
        val inventory = Bukkit.createInventory(holder, SIZE, TITLE)
        holder.attach(inventory)
        render(inventory, selected)
        player.openInventory(inventory)
    }

    fun refresh(player: Player, selected: Kit?) {
        val inventory = player.openInventory.topInventory
        if (inventory.holder !is KitMenuHolder) return
        render(inventory, selected)
    }

    fun isMenu(inventory: Inventory?): Boolean = inventory?.holder is KitMenuHolder

    fun kitAt(slot: Int): Kit? {
        if (slot < FIRST_SLOT) return null
        val offset = slot - FIRST_SLOT
        if (offset % SLOT_STRIDE != 0) return null
        return Kit.entries.getOrNull(offset / SLOT_STRIDE)
    }

    private fun render(inventory: Inventory, selected: Kit?) {
        val filler = filler()
        for (slot in 0 until SIZE) {
            inventory.setItem(slot, filler)
        }
        Kit.entries.forEachIndexed { index, kit ->
            inventory.setItem(FIRST_SLOT + index * SLOT_STRIDE, icon(kit, kit == selected))
        }
    }

    private fun filler(): ItemStack = ItemStack(Material.GRAY_STAINED_GLASS_PANE).apply {
        editMeta { it.displayName(Component.empty()) }
    }

    private fun icon(kit: Kit, selected: Boolean): ItemStack = ItemStack(kit.icon).apply {
        editMeta { meta ->
            meta.displayName(
                Component.text(kit.displayName, kit.color, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false)
            )
            val lore = mutableListOf<Component>()
            kit.description.forEach {
                lore += Component.text(it, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
            }
            lore += Component.empty()
            kit.items().forEach {
                lore += Component.text("• ", NamedTextColor.DARK_GRAY)
                    .append(Component.translatable(it.type))
                    .append(Component.text(" x${it.amount}", NamedTextColor.DARK_GRAY))
                    .decoration(TextDecoration.ITALIC, false)
            }
            lore += Component.empty()
            lore += if (selected) {
                Component.text("Selected", NamedTextColor.GREEN, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false)
            } else {
                Component.text("Click to select", NamedTextColor.YELLOW)
                    .decoration(TextDecoration.ITALIC, false)
            }
            meta.lore(lore)
            meta.setEnchantmentGlintOverride(selected)
        }
    }
}
