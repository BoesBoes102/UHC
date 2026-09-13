package com.boes.uhc.kit

import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

enum class Kit(
    val displayName: String,
    val color: NamedTextColor,
    val icon: Material,
    val description: List<String>,
) {
    LUMBER(
        displayName = "Lumber",
        color = NamedTextColor.RED,
        icon = Material.IRON_AXE,
        description = listOf("A stronger axe for clearing forests fast."),
    ) {
        override fun items(): List<ItemStack> = listOf(
            KitItems.pickaxe(efficiency = 3, unbreaking = 2),
            KitItems.axe(efficiency = 5, unbreaking = 3),
            ItemStack(Material.COOKED_BEEF, 16),
        )
    },

    MINER(
        displayName = "Miner",
        color = NamedTextColor.AQUA,
        icon = Material.IRON_PICKAXE,
        description = listOf("A stronger pickaxe and a water bucket."),
    ) {
        override fun items(): List<ItemStack> = listOf(
            KitItems.pickaxe(efficiency = 5, unbreaking = 3),
            KitItems.axe(efficiency = 3, unbreaking = 2),
            ItemStack(Material.WATER_BUCKET),
            ItemStack(Material.COOKED_BEEF, 16),
        )
    },

    REDSTONER(
        displayName = "Redstoner",
        color = NamedTextColor.LIGHT_PURPLE,
        icon = Material.REDSTONE,
        description = listOf("Blocks for traps and movement tech."),
    ) {
        override fun items(): List<ItemStack> = listOf(
            KitItems.pickaxe(efficiency = 3, unbreaking = 2),
            KitItems.axe(efficiency = 3, unbreaking = 2),
            ItemStack(Material.POINTED_DRIPSTONE, 8),
            ItemStack(Material.SLIME_BLOCK, 8),
            ItemStack(Material.STICKY_PISTON, 8),
            ItemStack(Material.HONEY_BLOCK, 8),
            ItemStack(Material.COOKED_BEEF, 16),
            ItemStack(Material.REDSTONE, 32),
        )
    },

    ENCHANTER(
        displayName = "Enchanter",
        color = NamedTextColor.GOLD,
        icon = Material.ENCHANTING_TABLE,
        description = listOf("An early enchanting setup."),
    ) {
        override fun items(): List<ItemStack> = listOf(
            KitItems.pickaxe(efficiency = 3, unbreaking = 2),
            KitItems.axe(efficiency = 3, unbreaking = 2),
            ItemStack(Material.ENCHANTING_TABLE),
            ItemStack(Material.EXPERIENCE_BOTTLE, 32),
            ItemStack(Material.BOOKSHELF, 15),
            ItemStack(Material.COOKED_BEEF, 16),
        )
    };

    abstract fun items(): List<ItemStack>

    fun give(player: Player) {
        items().forEach { player.inventory.addItem(it) }
    }

    companion object {
        val DEFAULT: Kit = MINER
    }
}

private object KitItems {

    fun pickaxe(efficiency: Int, unbreaking: Int): ItemStack =
        tool(Material.IRON_PICKAXE, efficiency, unbreaking)

    fun axe(efficiency: Int, unbreaking: Int): ItemStack =
        tool(Material.IRON_AXE, efficiency, unbreaking)

    private fun tool(material: Material, efficiency: Int, unbreaking: Int): ItemStack =
        ItemStack(material).apply {
            addEnchantment(Enchantment.EFFICIENCY, efficiency)
            addEnchantment(Enchantment.UNBREAKING, unbreaking)
        }
}
