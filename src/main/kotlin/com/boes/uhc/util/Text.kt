package com.boes.uhc.util

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration

object Text {

    fun prefix(): Component = Component.text()
        .append(Component.text("UHC", NamedTextColor.GOLD, TextDecoration.BOLD))
        .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
        .build()

    fun message(body: Component): Component = prefix().append(body)

    fun info(value: String): Component = message(Component.text(value, NamedTextColor.GRAY))

    fun success(value: String): Component = message(Component.text(value, NamedTextColor.GREEN))

    fun error(value: String): Component = message(Component.text(value, NamedTextColor.RED))

    fun clock(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }
}
