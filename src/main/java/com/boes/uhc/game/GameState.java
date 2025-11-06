package com.boes.uhc.game;

public enum GameState {
    STOPPED("Stopped"),
    PRE_GAME("Pre-Game"),
    COUNTDOWN("Countdown"),
    RUNNING("Running"),
    PVP_ENABLED("PvP Enabled");

    private final String displayName;

    GameState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}