package com.boes.uhc.game

import com.boes.uhc.kit.Kit
import org.bukkit.Location
import org.bukkit.inventory.ItemStack
import java.util.UUID

enum class ParticipantRole {
    COMPETITOR,
    SPECTATOR,
}

class Participant(
    val uuid: UUID,
    val name: String,
    val snapshot: PlayerSnapshot,
    var role: ParticipantRole,
) {
    var alive: Boolean = role == ParticipantRole.COMPETITOR
    var selectedKit: Kit? = null
    var kills: Int = 0
    var disconnectLocation: Location? = null
    var deathLocation: Location? = null
    var disconnectInventory: List<ItemStack> = emptyList()

    val isCompetitor: Boolean get() = role == ParticipantRole.COMPETITOR

    fun eliminate() {
        alive = false
        role = ParticipantRole.SPECTATOR
    }
}
