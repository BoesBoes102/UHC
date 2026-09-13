package com.boes.uhc.modifier

import org.bukkit.Material
import org.bukkit.Tag
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack

object ToolUpgrades {

    private const val MINIMUM_EFFICIENCY = 3
    private const val MINIMUM_UNBREAKING = 2

    fun apply(tool: ItemStack?) {
        if (tool == null || !isTool(tool.type)) return

        if (tool.getEnchantmentLevel(Enchantment.EFFICIENCY) < MINIMUM_EFFICIENCY) {
            tool.addUnsafeEnchantment(Enchantment.EFFICIENCY, MINIMUM_EFFICIENCY)
        }
        if (tool.getEnchantmentLevel(Enchantment.UNBREAKING) < MINIMUM_UNBREAKING) {
            tool.addUnsafeEnchantment(Enchantment.UNBREAKING, MINIMUM_UNBREAKING)
        }
    }

    private fun isTool(material: Material): Boolean =
        Tag.ITEMS_PICKAXES.isTagged(material) ||
            Tag.ITEMS_AXES.isTagged(material) ||
            Tag.ITEMS_SHOVELS.isTagged(material)
}
