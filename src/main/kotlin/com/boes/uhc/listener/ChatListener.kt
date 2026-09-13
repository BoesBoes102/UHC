package com.boes.uhc.listener

import com.boes.uhc.game.Game
import com.boes.uhc.util.Text
import io.papermc.paper.event.player.AsyncChatEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

class ChatListener(private val game: Game) : Listener {

    @EventHandler(ignoreCancelled = true)
    fun onChat(event: AsyncChatEvent) {
        if (!game.isActive) return
        event.isCancelled = true
        event.player.sendMessage(Text.error("Chat is disabled while a UHC game is running."))
    }
}
