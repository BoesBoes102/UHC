package com.boes.uhc.game;

import fr.mrmicky.fastboard.FastBoard;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class ScoreboardManager {
    private final Game game;
    private final Map<Player, FastBoard> boards = new HashMap<>();

    public ScoreboardManager(Game game) {
        this.game = game;
    }

    public void createBoard(Player player) {
        if (boards.containsKey(player) || (!game.isPlayerInGame(player) && !game.isSpectator(player))) {
            return;
        }

        FastBoard board = new FastBoard(player);
        board.updateTitle("§6§lUHC Game");

        boards.put(player, board);
        updateBoard(player);
    }

    public void updateBoard(Player player) {
        FastBoard board = boards.get(player);
        if (board == null || board.isDeleted()) {
            return;
        }

        GameState state = game.getState();
        java.util.List<String> lines = new java.util.ArrayList<>();

        lines.add(" ");
        lines.add("§eState: §f" + state.getDisplayName());

        int alive = game.getAlivePlayers();
        lines.add("§eAlive: §f" + alive);

        double borderSize = game.getCurrentBorderSize();
        lines.add("§eBorder Size: §f" + (int) borderSize);

        lines.add(" ");

        if (state == GameState.RUNNING || state == GameState.PVP_ENABLED) {
            if (game.isBorderShrinking()) {
                long timeRemaining = game.getBorderShrinkTimeRemaining();
                int minutes = (int) (timeRemaining / 60);
                int seconds = (int) (timeRemaining % 60);
                lines.add("§eBorder Shrinking: §f" + minutes + "m " + seconds + "s");
            } else {
                int secondsUntil = game.getBorderShrinkStartsInSeconds();
                int minutes = secondsUntil / 60;
                int seconds = secondsUntil % 60;
                lines.add("§eShrinks in: §f" + minutes + "m " + seconds + "s");
            }

            int pvpTime = game.getPvpStartsInSeconds();
            if (pvpTime > 0) {
                int pvpMinutes = pvpTime / 60;
                int pvpSeconds = pvpTime % 60;
                lines.add("§ePvP in: §f" + pvpMinutes + "m " + pvpSeconds + "s");
            } else {
                lines.add("§cPvP: §fEnabled");
            }
        } else if (state == GameState.COUNTDOWN) {
            lines.add("§eCountdown: §f" + game.getCountdownSeconds() + "s");
        }

        lines.add(" ");

        if (!game.isSpectator(player)) {
            Kit playerKit = game.getPlayerKit(player);
            lines.add("§eYour Kit: §f" + playerKit.getName());
        } else {
            lines.add("§eStatus: §fSpectating");
        }

        board.updateLines(lines.toArray(new String[0]));
    }

    public void deleteBoard(Player player) {
        FastBoard board = boards.remove(player);
        if (board != null && !board.isDeleted()) {
            board.delete();
        }
    }

    public void updateAllBoards() {
        for (Player player : boards.keySet()) {
            updateBoard(player);
        }
    }

    public void deleteAllBoards() {
        for (FastBoard board : boards.values()) {
            if (!board.isDeleted()) {
                board.delete();
            }
        }
        boards.clear();
    }
}