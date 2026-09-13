package com.boes.uhc.modifier

enum class Modifier(val configKey: String, val displayName: String, val description: String) {
    VEIN_MINER(
        "vein-miner",
        "Vein Miner",
        "Breaking one ore breaks the entire vein around it. Every block still costs a point of durability.",
    ),
    TREE_CAPITATOR(
        "tree-capitator",
        "Tree Capitator",
        "Breaking a single log fells the whole tree above it, so no more floating trunks.",
    ),
    AUTO_SMELT_ORES(
        "auto-smelt-ores",
        "Auto Smelt",
        "Ores drop their smelted result. Iron and gold ingots come straight out of the stone, no furnace needed.",
    ),
    AUTO_COOK_DROPS(
        "auto-cook-drops",
        "Cooked Drops",
        "Animals and mobs drop their food already cooked, so hunger is never a reason to stop moving.",
    ),
    SHARPENED_TOOLS(
        "sharpened-tools",
        "Sharpened Tools",
        "Every pickaxe, axe and shovel you craft or swing is kept at Efficiency III and Unbreaking II or better.",
    ),
    GOLDEN_HEADS(
        "golden-heads",
        "Golden Heads",
        "Players drop their head when they die. Surround one with gold ingots to craft a Golden Head, then right click it for instant regeneration and absorption hearts.",
    ),
}
