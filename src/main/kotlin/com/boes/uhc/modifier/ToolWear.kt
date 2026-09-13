package com.boes.uhc.modifier

import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable
import java.util.concurrent.ThreadLocalRandom

object ToolWear {

    fun damage(tool: ItemStack?, hits: Int) {
        if (tool == null || tool.type.maxDurability <= 0) return

        val meta = tool.itemMeta as? Damageable ?: return
        val unbreaking = tool.getEnchantmentLevel(Enchantment.UNBREAKING)
        val applied = (0 until hits).count { survivesUnbreaking(unbreaking) }
        if (applied == 0) return

        meta.damage = meta.damage + applied
        if (meta.damage >= tool.type.maxDurability) {
            tool.amount = 0
            return
        }
        tool.itemMeta = meta
    }

    private fun survivesUnbreaking(level: Int): Boolean =
        level <= 0 || ThreadLocalRandom.current().nextInt(level + 1) == 0
}
