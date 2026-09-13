package com.boes.uhc.game

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import java.util.UUID

class ParticipantRegistry {

    private val participants = LinkedHashMap<UUID, Participant>()

    fun register(participant: Participant) {
        participants[participant.uuid] = participant
    }

    operator fun get(uuid: UUID): Participant? = participants[uuid]

    operator fun get(player: Player): Participant? = participants[player.uniqueId]

    operator fun contains(player: Player): Boolean = participants.containsKey(player.uniqueId)

    fun all(): Collection<Participant> = participants.values.toList()

    fun alive(): List<Participant> = participants.values.filter { it.alive }

    fun aliveCount(): Int = participants.values.count { it.alive }

    fun onlinePlayers(): List<Player> = participants.keys.mapNotNull { Bukkit.getPlayer(it) }

    fun onlineAlivePlayers(): List<Player> = participants.values
        .filter { it.alive }
        .mapNotNull { Bukkit.getPlayer(it.uuid) }

    fun clear() = participants.clear()
}
