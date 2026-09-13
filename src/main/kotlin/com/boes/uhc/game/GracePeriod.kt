package com.boes.uhc.game

import com.boes.uhc.config.UHCConfig
import com.boes.uhc.ui.GraceBossBar
import com.boes.uhc.util.Tasks
import com.boes.uhc.util.Text
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin

class GracePeriod(plugin: Plugin, private val config: UHCConfig) {

    private val tasks = Tasks(plugin)
    private val bossBar = GraceBossBar()

    var remaining: Int = 0
        private set

    val active: Boolean get() = remaining > 0

    fun start(viewers: Collection<Player>, announce: (Component) -> Unit, onExpire: () -> Unit = {}) {
        remaining = config.pvpGraceSeconds
        bossBar.update(remaining, config.pvpGraceSeconds)
        viewers.forEach { bossBar.show(it) }

        tasks.everySecond {
            remaining--
            bossBar.update(remaining, config.pvpGraceSeconds)
            if (remaining > 0) return@everySecond

            tasks.cancelAll()
            bossBar.markExpired()
            announce(Text.message(Component.text("PvP is now enabled.", NamedTextColor.RED)))
            onExpire()
            tasks.later(20L * 10) { bossBar.hideAll() }
        }
    }

    fun show(player: Player) {
        if (remaining > 0) bossBar.show(player)
    }

    fun hide(player: Player) = bossBar.hide(player)

    fun stop() {
        tasks.cancelAll()
        bossBar.hideAll()
        remaining = 0
    }
}
