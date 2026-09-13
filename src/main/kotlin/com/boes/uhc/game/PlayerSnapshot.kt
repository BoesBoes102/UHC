package com.boes.uhc.game

import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.Registry
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.potion.PotionEffect

class PlayerSnapshot private constructor(
    private val location: Location,
    private val gameMode: GameMode,
    private val inventory: Array<ItemStack?>,
    private val enderChest: Array<ItemStack?>,
    private val heldSlot: Int,
    private val health: Double,
    private val absorption: Double,
    private val foodLevel: Int,
    private val saturation: Float,
    private val exhaustion: Float,
    private val level: Int,
    private val exp: Float,
    private val totalExperience: Int,
    private val effects: Collection<PotionEffect>,
    private val fireTicks: Int,
    private val freezeTicks: Int,
    private val remainingAir: Int,
    private val fallDistance: Float,
    private val allowFlight: Boolean,
    private val flying: Boolean,
    private val walkSpeed: Float,
    private val flySpeed: Float,
    private val invulnerable: Boolean,
    private val attributes: Map<Attribute, AttributeState>,
) {

    private class AttributeState(val baseValue: Double, val modifiers: List<AttributeModifier>)

    fun restore(player: Player) {
        restoreAttributes(player)

        player.gameMode = gameMode
        player.inventory.contents = inventory
        player.inventory.heldItemSlot = heldSlot
        player.enderChest.contents = enderChest
        player.activePotionEffects.forEach { player.removePotionEffect(it.type) }
        effects.forEach { player.addPotionEffect(it) }
        player.health = health.coerceIn(0.0, player.getAttribute(Attribute.MAX_HEALTH)?.value ?: health)
        player.absorptionAmount = absorption
        player.foodLevel = foodLevel
        player.saturation = saturation
        player.exhaustion = exhaustion
        player.level = level
        player.exp = exp
        player.totalExperience = totalExperience
        player.fireTicks = fireTicks
        player.freezeTicks = freezeTicks
        player.remainingAir = remainingAir
        player.fallDistance = fallDistance
        player.allowFlight = allowFlight
        player.isFlying = flying && allowFlight
        player.walkSpeed = walkSpeed
        player.flySpeed = flySpeed
        player.isInvulnerable = invulnerable
        player.teleport(location)
    }

    private fun restoreAttributes(player: Player) {
        attributes.forEach { (attribute, state) ->
            val instance = player.getAttribute(attribute) ?: return@forEach
            instance.modifiers.toList().forEach { instance.removeModifier(it) }
            instance.baseValue = state.baseValue
            state.modifiers.forEach { instance.addModifier(it) }
        }
    }

    companion object {
        fun capture(player: Player): PlayerSnapshot = PlayerSnapshot(
            location = player.location.clone(),
            gameMode = player.gameMode,
            inventory = player.inventory.contents.map { it?.clone() }.toTypedArray(),
            enderChest = player.enderChest.contents.map { it?.clone() }.toTypedArray(),
            heldSlot = player.inventory.heldItemSlot,
            health = player.health,
            absorption = player.absorptionAmount,
            foodLevel = player.foodLevel,
            saturation = player.saturation,
            exhaustion = player.exhaustion,
            level = player.level,
            exp = player.exp,
            totalExperience = player.totalExperience,
            effects = player.activePotionEffects.map { PotionEffect(it.type, it.duration, it.amplifier, it.isAmbient, it.hasParticles(), it.hasIcon()) },
            fireTicks = player.fireTicks,
            freezeTicks = player.freezeTicks,
            remainingAir = player.remainingAir,
            fallDistance = player.fallDistance,
            allowFlight = player.allowFlight,
            flying = player.isFlying,
            walkSpeed = player.walkSpeed,
            flySpeed = player.flySpeed,
            invulnerable = player.isInvulnerable,
            attributes = captureAttributes(player),
        )

        private fun captureAttributes(player: Player): Map<Attribute, AttributeState> =
            Registry.ATTRIBUTE.mapNotNull { attribute ->
                val instance = player.getAttribute(attribute) ?: return@mapNotNull null
                attribute to AttributeState(instance.baseValue, instance.modifiers.toList())
            }.toMap()
    }
}
