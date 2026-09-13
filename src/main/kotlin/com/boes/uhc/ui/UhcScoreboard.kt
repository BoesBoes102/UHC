package com.boes.uhc.ui

import com.boes.uhc.util.Text
import fr.mrmicky.fastboard.adventure.FastBoard
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.entity.Player
import java.util.UUID

class UhcScoreboard {

    private val boards = mutableMapOf<UUID, FastBoard>()

    private val title: Component = Component.text("UHC", NamedTextColor.GOLD, TextDecoration.BOLD)

    private val separator: Component =
        Component.text("─".repeat(13), NamedTextColor.DARK_GRAY, TextDecoration.STRIKETHROUGH)

    fun attach(player: Player) {
        if (boards.containsKey(player.uniqueId)) return
        val board = FastBoard(player)
        board.updateTitle(title)
        boards[player.uniqueId] = board
    }

    fun detach(player: Player) {
        val board = boards.remove(player.uniqueId) ?: return
        if (!board.isDeleted) board.delete()
    }

    fun detachAll() {
        boards.values.filterNot { it.isDeleted }.forEach { it.delete() }
        boards.clear()
    }

    fun render(state: ScoreboardState) {
        val lines = buildLines(state)
        boards.values.filterNot { it.isDeleted }.forEach { it.updateLines(lines) }
    }

    private fun buildLines(state: ScoreboardState): List<Component> {
        val lines = mutableListOf<Component>()
        lines += separator
        lines += entry("Border", "${state.borderSize}", NamedTextColor.AQUA)
        lines += entry("Players", "${state.playersLeft}", NamedTextColor.GREEN)
        lines += entry("Time", Text.clock(state.elapsedSeconds), NamedTextColor.YELLOW)
        lines += separator
        return lines
    }

    private fun entry(label: String, value: String, valueColor: NamedTextColor): Component = Component.text()
        .append(Component.text("$label: ", NamedTextColor.GOLD))
        .append(Component.text(value, valueColor, TextDecoration.BOLD))
        .build()
}
