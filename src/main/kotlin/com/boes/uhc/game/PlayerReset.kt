package com.boes.uhc.game

import org.bukkit.GameMode
import org.bukkit.Registry
import org.bukkit.attribute.Attribute
import org.bukkit.entity.Player

object PlayerReset {

    private const val START_SATURATION = 5.0f

    fun wipe(player: Player) {
        resetAttributes(player)

        player.activePotionEffects.forEach { player.removePotionEffect(it.type) }
        player.inventory.clear()
        player.inventory.armorContents = arrayOfNulls(4)
        player.inventory.setItemInOffHand(null)
        player.inventory.heldItemSlot = 0
        player.enderChest.clear()

        player.health = player.getAttribute(Attribute.MAX_HEALTH)?.value ?: 20.0
        player.absorptionAmount = 0.0
        player.foodLevel = 20
        player.saturation = START_SATURATION
        player.exhaustion = 0.0f
        player.level = 0
        player.exp = 0.0f
        player.totalExperience = 0
        player.fireTicks = 0
        player.freezeTicks = 0
        player.fallDistance = 0.0f
        player.walkSpeed = 0.2f
        player.flySpeed = 0.1f
        player.allowFlight = false
        player.isFlying = false
        player.isInvulnerable = false
        player.gameMode = GameMode.SURVIVAL
    }

    fun toSpectator(player: Player) {
        player.activePotionEffects.forEach { player.removePotionEffect(it.type) }
        player.fireTicks = 0
        player.gameMode = GameMode.SPECTATOR
    }

    private fun resetAttributes(player: Player) {
        val defaults = player.type.takeIf { it.hasDefaultAttributes() }?.defaultAttributes
        Registry.ATTRIBUTE.forEach { attribute ->
            val instance = player.getAttribute(attribute) ?: return@forEach
            instance.modifiers.toList().forEach { instance.removeModifier(it) }
            instance.baseValue = defaults?.getAttribute(attribute)?.baseValue ?: attribute.defaultValue
        }
    }
}
