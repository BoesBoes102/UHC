package com.boes.uhc.config

import com.boes.uhc.modifier.Modifier
import org.bukkit.configuration.file.FileConfiguration

class UHCConfig(private val config: FileConfiguration) {

    val worldName: String get() = config.getString("world.name") ?: "uhc_world"
    val pregenerate: Boolean get() = config.getBoolean("world.pregenerate", true)
    val pregenerateChunksPerTick: Int get() = config.getInt("world.pregenerate-chunks-per-tick", 8)

    val initialBorderSize: Double get() = config.getDouble("world-border.initial-size", 1000.0)
    val finalBorderSize: Double get() = config.getDouble("world-border.final-size", 50.0)
    val borderGraceSeconds: Int get() = config.getInt("world-border.grace-period", 600)
    val borderShrinkSpeed: Double get() = config.getDouble("world-border.shrink-speed", 0.5)
    val borderWarningDistance: Int get() = config.getInt("world-border.warning-distance", 50)
    val borderDamageAmount: Double get() = config.getDouble("world-border.damage-amount", 0.2)

    val pvpGraceSeconds: Int get() = config.getInt("pvp.grace-period", 900)

    val ringInnerPercent: Double get() = config.getDouble("scatter.ring-inner-percent", 0.7)
    val ringOuterPercent: Double get() = config.getDouble("scatter.ring-outer-percent", 0.95)
    val scatterMinimumDistance: Double get() = config.getDouble("scatter.minimum-distance", 40.0)
    val scatterAttempts: Int get() = config.getInt("scatter.attempts", 40)

    val kitSelectionSeconds: Int get() = config.getInt("phases.kit-selection-seconds", 30)
    val releaseCooldownSeconds: Int get() = config.getInt("phases.release-cooldown-seconds", 10)

    val rejoinGraceSeconds: Int get() = config.getInt("rejoin.grace-seconds", 60)

    val restoreDelaySeconds: Int get() = config.getInt("end.restore-delay-seconds", 60)
    val teleportIntervalTicks: Long get() = config.getLong("teleports.interval-ticks", 5L).coerceAtLeast(1L)

    val goldenHeadRegenerationSeconds: Int get() = config.getInt("golden-head.regeneration-seconds", 5)
    val goldenHeadRegenerationAmplifier: Int get() = config.getInt("golden-head.regeneration-amplifier", 1)
    val goldenHeadAbsorptionHearts: Int get() = config.getInt("golden-head.absorption-hearts", 4)
    val goldenHeadAbsorptionSeconds: Int get() = config.getInt("golden-head.absorption-seconds", 120)

    fun isEnabled(modifier: Modifier): Boolean = config.getBoolean("modifiers.${modifier.configKey}", true)

    fun enabledModifiers(): List<Modifier> = Modifier.entries.filter { isEnabled(it) }
}
