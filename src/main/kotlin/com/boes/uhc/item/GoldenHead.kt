package com.boes.uhc.item

import com.boes.uhc.config.UHCConfig
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.SkullMeta
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.Plugin
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType

class GoldenHead(plugin: Plugin, private val config: UHCConfig) {

    private val goldenKey = NamespacedKey(plugin, "golden_head")
    private val victimHeadKey = NamespacedKey(plugin, "victim_head")
    private val victimNameKey = NamespacedKey(plugin, "victim_head_name")

    fun createVictimHead(victim: Player): ItemStack = ItemStack(Material.PLAYER_HEAD).apply {
        editMeta(SkullMeta::class.java) { meta ->
            meta.playerProfile = victim.playerProfile
            meta.displayName(
                Component.text("${victim.name}'s Head", NamedTextColor.WHITE)
                    .decoration(TextDecoration.ITALIC, false)
            )
            meta.lore(
                listOf(
                    Component.text("Surround with gold ingots to craft", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                    Component.text("a Golden Head.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                )
            )
            meta.persistentDataContainer.set(victimHeadKey, PersistentDataType.BYTE, 1.toByte())
            meta.persistentDataContainer.set(victimNameKey, PersistentDataType.STRING, victim.name)
        }
    }

    fun isVictimHead(item: ItemStack?): Boolean {
        if (item == null || item.type != Material.PLAYER_HEAD) return false
        val meta = item.itemMeta ?: return false
        return meta.persistentDataContainer.has(victimHeadKey, PersistentDataType.BYTE)
    }

    fun createFromVictimHead(victimHead: ItemStack): ItemStack {
        val sourceMeta = victimHead.itemMeta as? SkullMeta
        val victimName = sourceMeta?.persistentDataContainer?.get(victimNameKey, PersistentDataType.STRING) ?: "Unknown"
        return ItemStack(Material.PLAYER_HEAD).apply {
            editMeta(SkullMeta::class.java) { meta ->
                meta.playerProfile = sourceMeta?.playerProfile
                meta.displayName(
                    Component.text("Golden Head", NamedTextColor.GOLD, TextDecoration.BOLD)
                        .decoration(TextDecoration.ITALIC, false)
                )
                meta.lore(
                    listOf(
                        Component.text("Head of $victimName", NamedTextColor.GRAY)
                            .decoration(TextDecoration.ITALIC, false),
                        Component.empty(),
                        Component.text("Right click to eat instantly.", NamedTextColor.YELLOW)
                            .decoration(TextDecoration.ITALIC, false),
                    )
                )
                meta.persistentDataContainer.set(goldenKey, PersistentDataType.BYTE, 1.toByte())
            }
        }
    }

    fun sampleVictimHeadIcon(): ItemStack = ItemStack(Material.PLAYER_HEAD).apply {
        editMeta(SkullMeta::class.java) { meta ->
            meta.displayName(
                Component.text("Victim's Head", NamedTextColor.WHITE)
                    .decoration(TextDecoration.ITALIC, false)
            )
        }
    }

    fun sampleGoldenHeadIcon(): ItemStack = ItemStack(Material.PLAYER_HEAD).apply {
        editMeta(SkullMeta::class.java) { meta ->
            meta.displayName(
                Component.text("Golden Head", NamedTextColor.GOLD, TextDecoration.BOLD)
                    .decoration(TextDecoration.ITALIC, false)
            )
            meta.lore(
                listOf(
                    Component.text("Crafted from any player's head", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                    Component.empty(),
                    Component.text("Right click to eat instantly.", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false),
                )
            )
        }
    }

    fun isGoldenHead(item: ItemStack?): Boolean {
        if (item == null || item.type != Material.PLAYER_HEAD) return false
        val meta = item.itemMeta ?: return false
        return meta.persistentDataContainer.has(goldenKey, PersistentDataType.BYTE)
    }

    fun eat(player: Player) {
        player.addPotionEffect(
            PotionEffect(
                PotionEffectType.REGENERATION,
                config.goldenHeadRegenerationSeconds * 20,
                config.goldenHeadRegenerationAmplifier,
            )
        )
        player.addPotionEffect(
            PotionEffect(
                PotionEffectType.ABSORPTION,
                config.goldenHeadAbsorptionSeconds * 20,
                absorptionAmplifier(),
            )
        )
        player.playSound(player.location, Sound.ENTITY_PLAYER_BURP, 1f, 1f)
        player.playSound(player.location, Sound.ENTITY_GENERIC_EAT, 1f, 1f)
    }

    private fun absorptionAmplifier(): Int = ((config.goldenHeadAbsorptionHearts / 2) - 1).coerceAtLeast(0)
}
