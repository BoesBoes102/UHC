package com.boes.uhc.modifier

import org.bukkit.Material
import org.bukkit.Tag

object BlockMaterials {

    private val smeltedOres: Map<Material, Material> = mapOf(
        Material.IRON_ORE to Material.IRON_INGOT,
        Material.DEEPSLATE_IRON_ORE to Material.IRON_INGOT,
        Material.RAW_IRON to Material.IRON_INGOT,
        Material.GOLD_ORE to Material.GOLD_INGOT,
        Material.DEEPSLATE_GOLD_ORE to Material.GOLD_INGOT,
        Material.RAW_GOLD to Material.GOLD_INGOT,
        Material.COPPER_ORE to Material.COPPER_INGOT,
        Material.DEEPSLATE_COPPER_ORE to Material.COPPER_INGOT,
        Material.RAW_COPPER to Material.COPPER_INGOT,
        Material.ANCIENT_DEBRIS to Material.NETHERITE_SCRAP,
    )

    private val cookedDrops: Map<Material, Material> = mapOf(
        Material.BEEF to Material.COOKED_BEEF,
        Material.PORKCHOP to Material.COOKED_PORKCHOP,
        Material.CHICKEN to Material.COOKED_CHICKEN,
        Material.RABBIT to Material.COOKED_RABBIT,
        Material.MUTTON to Material.COOKED_MUTTON,
        Material.SALMON to Material.COOKED_SALMON,
        Material.COD to Material.COOKED_COD,
    )

    private val oreExperience: Map<Material, IntRange> = mapOf(
        Material.COAL_ORE to 0..2,
        Material.DEEPSLATE_COAL_ORE to 0..2,
        Material.DIAMOND_ORE to 3..7,
        Material.DEEPSLATE_DIAMOND_ORE to 3..7,
        Material.EMERALD_ORE to 3..7,
        Material.DEEPSLATE_EMERALD_ORE to 3..7,
        Material.LAPIS_ORE to 2..5,
        Material.DEEPSLATE_LAPIS_ORE to 2..5,
        Material.NETHER_QUARTZ_ORE to 2..5,
        Material.REDSTONE_ORE to 1..5,
        Material.DEEPSLATE_REDSTONE_ORE to 1..5,
    )

    fun isOre(material: Material): Boolean = material.name.endsWith("_ORE") || material == Material.ANCIENT_DEBRIS

    fun isLog(material: Material): Boolean = Tag.LOGS.isTagged(material)

    fun smelted(material: Material): Material? = smeltedOres[material]

    fun cooked(material: Material): Material? = cookedDrops[material]

    fun experienceFor(material: Material): IntRange? = oreExperience[material]
}
