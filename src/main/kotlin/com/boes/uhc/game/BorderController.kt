package com.boes.uhc.game

import com.boes.uhc.config.UHCConfig
import com.boes.uhc.util.Tasks
import com.boes.uhc.util.Text
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.World
import org.bukkit.plugin.Plugin

class BorderController(plugin: Plugin, private val config: UHCConfig) {

    private val tasks = Tasks(plugin)
    private var world: World? = null

    var graceRemaining: Int = 0
        private set

    var shrinking: Boolean = false
        private set

    val currentSize: Int get() = world?.worldBorder?.size?.toInt() ?: config.initialBorderSize.toInt()

    fun start(world: World, announce: (Component) -> Unit) {
        this.world = world
        this.shrinking = false
        this.graceRemaining = config.borderGraceSeconds

        world.worldBorder.apply {
            setCenter(0.0, 0.0)
            size = config.initialBorderSize
            warningDistance = config.borderWarningDistance
            damageAmount = config.borderDamageAmount
        }

        tasks.everySecond {
            graceRemaining--
            if (graceRemaining > 0) return@everySecond

            tasks.cancelAll()
            beginShrink(world, announce)
        }
    }

    fun stop() {
        tasks.cancelAll()
        world = null
        shrinking = false
        graceRemaining = 0
    }

    private fun beginShrink(world: World, announce: (Component) -> Unit) {
        shrinking = true
        val distance = config.initialBorderSize - config.finalBorderSize
        val seconds = (distance / config.borderShrinkSpeed).toLong().coerceAtLeast(1L)
        world.worldBorder.changeSize(config.finalBorderSize, seconds * 20L)

        announce(
            Text.message(
                Component.text("The border is now shrinking to ", NamedTextColor.RED)
                    .append(Component.text(config.finalBorderSize.toInt().toString(), NamedTextColor.WHITE))
                    .append(Component.text(" over ", NamedTextColor.RED))
                    .append(Component.text(Text.clock(seconds.toInt()), NamedTextColor.WHITE))
            )
        )
    }
}
