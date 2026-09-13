package com.boes.uhc.game

enum class MovementLock {
    NONE,
    POSITION,
    TOTAL,
}

enum class GamePhase(val displayName: String, val movementLock: MovementLock) {
    IDLE("Idle", MovementLock.NONE),
    PREPARING("Preparing", MovementLock.TOTAL),
    KIT_SELECTION("Kit Selection", MovementLock.TOTAL),
    RELEASE("Release", MovementLock.POSITION),
    RUNNING("Running", MovementLock.NONE),
    ENDING("Ending", MovementLock.NONE);

    val isActive: Boolean get() = this != IDLE

    val blocksWorldInteraction: Boolean get() = this == PREPARING || this == KIT_SELECTION || this == RELEASE
}
