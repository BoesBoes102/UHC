package com.boes.uhc.item

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

object CustomItems {

    fun infernoBow(): ItemStack = named(Material.BOW, "Inferno Bow", NamedTextColor.LIGHT_PURPLE) {
        addEnchant(Enchantment.POWER, 3, true)
        addEnchant(Enchantment.FLAME, 1, true)
    }

    fun warHelmet(): ItemStack = warPiece(Material.IRON_HELMET, "War Helmet")

    fun warChestplate(): ItemStack = warPiece(Material.IRON_CHESTPLATE, "War Chestplate")

    fun warLeggings(): ItemStack = warPiece(Material.IRON_LEGGINGS, "War Leggings")

    fun warBoots(): ItemStack = warPiece(Material.IRON_BOOTS, "War Boots")

    fun warAxe(): ItemStack = named(Material.IRON_AXE, "War Axe", NamedTextColor.GREEN) {
        addEnchant(Enchantment.SHARPNESS, 3, true)
        addEnchant(Enchantment.FIRE_ASPECT, 1, true)
    }

    fun glowstoneDust(amount: Int = 3): ItemStack = ItemStack(Material.GLOWSTONE_DUST, amount)

    fun blazeRod(amount: Int = 1): ItemStack = ItemStack(Material.BLAZE_ROD, amount)

    fun leatherEconomy(amount: Int = 8): ItemStack = named(Material.LEATHER, "Leather Economy", NamedTextColor.GREEN, amount) {}

    fun bottleOEnchanting(amount: Int = 1): ItemStack = named(Material.EXPERIENCE_BOTTLE, "Bottle o' Enchanting", NamedTextColor.YELLOW, amount) {}

    fun arrowPack(amount: Int = 20): ItemStack = named(Material.ARROW, "Arrow Pack", NamedTextColor.GRAY, amount) {}

    fun lightApple(): ItemStack = named(Material.GOLDEN_APPLE, "Light Apple", NamedTextColor.GOLD) {}

    fun lightEnchantingTable(): ItemStack = named(Material.ENCHANTING_TABLE, "Light Enchantment Table", NamedTextColor.LIGHT_PURPLE) {}

    fun lightAnvil(): ItemStack = named(Material.ANVIL, "Light Anvil", NamedTextColor.GRAY) {}

    private fun warPiece(material: Material, name: String): ItemStack = named(material, name, NamedTextColor.GREEN) {
        addEnchant(Enchantment.PROTECTION, 3, true)
        addEnchant(Enchantment.FIRE_PROTECTION, 2, true)
    }

    private fun named(
        material: Material,
        name: String,
        color: NamedTextColor,
        amount: Int = 1,
        configure: ItemMeta.() -> Unit,
    ): ItemStack = ItemStack(material, amount).apply {
        editMeta { meta ->
            meta.displayName(
                Component.text(name, color, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false)
            )
            meta.configure()
        }
    }
}
