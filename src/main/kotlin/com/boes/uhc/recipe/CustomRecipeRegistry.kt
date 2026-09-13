package com.boes.uhc.recipe

import com.boes.uhc.item.CustomItems
import com.boes.uhc.item.GoldenHead
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.RecipeChoice
import org.bukkit.inventory.ShapedRecipe
import org.bukkit.inventory.ShapelessRecipe
import org.bukkit.plugin.Plugin

class CustomRecipeRegistry(private val plugin: Plugin, private val goldenHead: GoldenHead) {

    val all: List<CraftingRecipe> by lazy { buildBookEntries() }

    fun registerBukkitRecipes() {
        Bukkit.addRecipe(infernoBowRecipe())
        Bukkit.addRecipe(warHelmetRecipe())
        Bukkit.addRecipe(warChestplateRecipe())
        Bukkit.addRecipe(warLeggingsRecipe())
        Bukkit.addRecipe(warBootsRecipe())
        Bukkit.addRecipe(warAxeRecipe())
        Bukkit.addRecipe(glowstoneDustRecipe())
        Bukkit.addRecipe(blazeRodRecipe())
        Bukkit.addRecipe(leatherEconomyRecipe())
        Bukkit.addRecipe(bottleOEnchantingRecipe())
        Bukkit.addRecipe(arrowPackRecipe())
        Bukkit.addRecipe(lightAppleRecipe())
        Bukkit.addRecipe(lightEnchantingTableRecipe())
        Bukkit.addRecipe(lightAnvilRecipe())
        Bukkit.addRecipe(netherWartEconomyRecipe())
    }

    private fun key(name: String) = NamespacedKey(plugin, name)

    private fun infernoBowRecipe(): ShapedRecipe =
        ShapedRecipe(key("inferno_bow"), CustomItems.infernoBow())
            .shape(" G ", "GBG", " R ")
            .setIngredient('G', Material.GLOWSTONE_DUST)
            .setIngredient('B', Material.BOW)
            .setIngredient('R', Material.IRON_BLOCK)

    private fun warHelmetRecipe(): ShapedRecipe =
        ShapedRecipe(key("war_helmet"), CustomItems.warHelmet())
            .shape("III", "IPI", "   ")
            .setIngredient('I', Material.IRON_INGOT)
            .setIngredient('P', Material.IRON_BLOCK)

    private fun warChestplateRecipe(): ShapedRecipe =
        ShapedRecipe(key("war_chestplate"), CustomItems.warChestplate())
            .shape("I I", "IPI", "III")
            .setIngredient('I', Material.IRON_INGOT)
            .setIngredient('P', Material.IRON_BLOCK)

    private fun warLeggingsRecipe(): ShapedRecipe =
        ShapedRecipe(key("war_leggings"), CustomItems.warLeggings())
            .shape("III", "I I", "IPI")
            .setIngredient('I', Material.IRON_INGOT)
            .setIngredient('P', Material.IRON_BLOCK)

    private fun warBootsRecipe(): ShapedRecipe =
        ShapedRecipe(key("war_boots"), CustomItems.warBoots())
            .shape("   ", "I I", "IPI")
            .setIngredient('I', Material.IRON_INGOT)
            .setIngredient('P', Material.IRON_BLOCK)

    private fun warAxeRecipe(): ShapedRecipe =
        ShapedRecipe(key("war_axe"), CustomItems.warAxe())
            .shape("IIP", "IS ", " S ")
            .setIngredient('I', Material.IRON_INGOT)
            .setIngredient('S', Material.STICK)
            .setIngredient('P', Material.IRON_BLOCK)

    private fun glowstoneDustRecipe(): ShapedRecipe =
        ShapedRecipe(key("glowstone_dust_economy"), CustomItems.glowstoneDust())
            .shape("   ", "RF ", "   ")
            .setIngredient('R', Material.REDSTONE_BLOCK)
            .setIngredient('F', Material.FLINT_AND_STEEL)

    private fun blazeRodRecipe(): ShapelessRecipe =
        ShapelessRecipe(key("blaze_rod_economy"), CustomItems.blazeRod())
            .addIngredient(2, Material.LAVA_BUCKET)
            .addIngredient(2, Material.GLASS)
            .addIngredient(1, Material.GUNPOWDER)

    private fun leatherEconomyRecipe(): ShapedRecipe =
        ShapedRecipe(key("leather_economy"), CustomItems.leatherEconomy())
            .shape("SRS", "RRR", "SSS")
            .setIngredient('R', Material.ROTTEN_FLESH)
            .setIngredient('S', Material.STICK)

    private fun bottleOEnchantingRecipe(): ShapedRecipe =
        ShapedRecipe(key("bottle_o_enchanting"), CustomItems.bottleOEnchanting())
            .shape("   ", "RBR", "   ")
            .setIngredient('R', Material.REDSTONE)
            .setIngredient('B', Material.GLASS_BOTTLE)

    private fun arrowPackRecipe(): ShapedRecipe =
        ShapedRecipe(key("arrow_pack"), CustomItems.arrowPack())
            .shape("FFF", "SSS", "TTT")
            .setIngredient('F', Material.FLINT)
            .setIngredient('S', Material.STICK)
            .setIngredient('T', Material.FEATHER)

    private fun lightAppleRecipe(): ShapedRecipe =
        ShapedRecipe(key("light_apple"), CustomItems.lightApple())
            .shape(" G ", "GAG", " G ")
            .setIngredient('G', Material.GOLD_INGOT)
            .setIngredient('A', Material.APPLE)

    private fun lightEnchantingTableRecipe(): ShapedRecipe =
        ShapedRecipe(key("light_enchanting_table"), CustomItems.lightEnchantingTable())
            .shape("   ", "DBD", "O O")
            .setIngredient('D', Material.DIAMOND)
            .setIngredient('B', Material.BOOK)
            .setIngredient('O', Material.OBSIDIAN)

    private fun lightAnvilRecipe(): ShapedRecipe =
        ShapedRecipe(key("light_anvil"), CustomItems.lightAnvil())
            .shape("PPP", " I ", "PPP")
            .setIngredient('I', Material.IRON_BLOCK)
            .setIngredient('P', Material.IRON_INGOT)

    private fun netherWartEconomyRecipe(): ShapelessRecipe =
        ShapelessRecipe(key("nether_wart_economy"), ItemStack(Material.NETHER_WART))
            .addIngredient(RecipeChoice.MaterialChoice(Material.POTATO, Material.CARROT))
            .addIngredient(1, Material.WHEAT_SEEDS)
            .addIngredient(1, Material.WHEAT)

    private fun buildBookEntries(): List<CraftingRecipe> = listOf(
        CraftingRecipe("Inferno Bow", gridOf(infernoBowRecipe()), CustomItems.infernoBow()),
        CraftingRecipe("War Helmet", gridOf(warHelmetRecipe()), CustomItems.warHelmet()),
        CraftingRecipe("War Chestplate", gridOf(warChestplateRecipe()), CustomItems.warChestplate()),
        CraftingRecipe("War Leggings", gridOf(warLeggingsRecipe()), CustomItems.warLeggings()),
        CraftingRecipe("War Boots", gridOf(warBootsRecipe()), CustomItems.warBoots()),
        CraftingRecipe("War Axe", gridOf(warAxeRecipe()), CustomItems.warAxe()),
        CraftingRecipe("Glowstone Dust", gridOf(glowstoneDustRecipe()), CustomItems.glowstoneDust()),
        CraftingRecipe("Blaze Rod", shapelessGridOf(blazeRodRecipe()), CustomItems.blazeRod()),
        CraftingRecipe("Leather Economy", gridOf(leatherEconomyRecipe()), CustomItems.leatherEconomy()),
        CraftingRecipe("Bottle o' Enchanting", gridOf(bottleOEnchantingRecipe()), CustomItems.bottleOEnchanting()),
        CraftingRecipe("Arrow Pack", gridOf(arrowPackRecipe()), CustomItems.arrowPack()),
        CraftingRecipe("Light Apple", gridOf(lightAppleRecipe()), CustomItems.lightApple()),
        CraftingRecipe("Light Enchantment Table", gridOf(lightEnchantingTableRecipe()), CustomItems.lightEnchantingTable()),
        CraftingRecipe("Light Anvil", gridOf(lightAnvilRecipe()), CustomItems.lightAnvil()),
        CraftingRecipe("Nether Wart Economy", shapelessGridOf(netherWartEconomyRecipe()), ItemStack(Material.NETHER_WART)),
        CraftingRecipe("Golden Head", goldenHeadGrid(), goldenHead.sampleGoldenHeadIcon()),
    )

    private fun goldenHeadGrid(): List<ItemStack?> = listOf(
        ItemStack(Material.GOLD_INGOT), ItemStack(Material.GOLD_INGOT), ItemStack(Material.GOLD_INGOT),
        ItemStack(Material.GOLD_INGOT), goldenHead.sampleVictimHeadIcon(), ItemStack(Material.GOLD_INGOT),
        ItemStack(Material.GOLD_INGOT), ItemStack(Material.GOLD_INGOT), ItemStack(Material.GOLD_INGOT),
    )

    private fun gridOf(recipe: ShapedRecipe): List<ItemStack?> {
        val shape = recipe.shape
        val choices = recipe.choiceMap
        val grid = arrayOfNulls<ItemStack>(9)
        for (row in shape.indices) {
            for (col in shape[row].indices) {
                val choice = choices[shape[row][col]] ?: continue
                grid[row * 3 + col] = choice.itemStack
            }
        }
        return grid.toList()
    }

    private fun shapelessGridOf(recipe: ShapelessRecipe): List<ItemStack?> {
        val grid = arrayOfNulls<ItemStack>(9)
        recipe.choiceList.forEachIndexed { index, choice: RecipeChoice ->
            if (index < grid.size) grid[index] = choice.itemStack
        }
        return grid.toList()
    }
}
