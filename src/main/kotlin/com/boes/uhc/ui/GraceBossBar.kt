package com.boes.uhc.ui

import com.boes.uhc.util.Text
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.entity.Player

class GraceBossBar {

    private val bar: BossBar = BossBar.bossBar(
        Component.empty(),
        1.0f,
        BossBar.Color.RED,
        BossBar.Overlay.PROGRESS,
    )

    private val viewers = mutableSetOf<Player>()

    fun show(player: Player) {
        if (viewers.add(player)) player.showBossBar(bar)
    }

    fun hide(player: Player) {
        if (viewers.remove(player)) player.hideBossBar(bar)
    }

    fun hideAll() {
        viewers.forEach { it.hideBossBar(bar) }
        viewers.clear()
    }

    fun update(remainingSeconds: Int, totalSeconds: Int) {
        val safeTotal = totalSeconds.coerceAtLeast(1)
        bar.progress((remainingSeconds.toFloat() / safeTotal).coerceIn(0.0f, 1.0f))
        bar.name(
            Component.text()
                .append(Component.text("Grace Period", NamedTextColor.RED, TextDecoration.BOLD))
                .append(Component.text(" • ", NamedTextColor.DARK_GRAY))
                .append(Component.text(Text.clock(remainingSeconds), NamedTextColor.WHITE))
                .append(Component.text(" left", NamedTextColor.GRAY))
                .build()
        )
    }

    fun markExpired() {
        bar.progress(0.0f)
        bar.name(Component.text("PvP is enabled", NamedTextColor.RED, TextDecoration.BOLD))
    }
}
