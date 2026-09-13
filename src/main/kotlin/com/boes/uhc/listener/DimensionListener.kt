package com.boes.uhc.listener

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityPortalEvent
import org.bukkit.event.player.PlayerPortalEvent
import org.bukkit.event.world.PortalCreateEvent

class DimensionListener : Listener {

    @EventHandler(ignoreCancelled = true)
    fun onPortalCreate(event: PortalCreateEvent) {
        event.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true)
    fun onPlayerPortal(event: PlayerPortalEvent) {
        event.isCancelled = true
    }

    @EventHandler(ignoreCancelled = true)
    fun onEntityPortal(event: EntityPortalEvent) {
        event.isCancelled = true
    }
}
