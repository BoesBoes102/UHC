package com.boes.uhc;

import org.bukkit.plugin.java.JavaPlugin;
import co.aikar.commands.PaperCommandManager;

import com.boes.uhc.game.Game;
import com.boes.uhc.game.ScoreboardManager;
import com.boes.uhc.commands.UHCCommands;
import com.boes.uhc.listeners.GameListener;
import com.boes.uhc.listeners.EventTwistListener;

public class UHCEvent extends JavaPlugin {
    private Game game;
    private ScoreboardManager scoreboardManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        game = new Game(this);
        scoreboardManager = new ScoreboardManager(game);
        game.setScoreboardManager(scoreboardManager);

        PaperCommandManager commandManager = new PaperCommandManager(this);
        commandManager.registerCommand(new UHCCommands(game));

        getServer().getPluginManager().registerEvents(new GameListener(game, scoreboardManager), this);
        getServer().getPluginManager().registerEvents(new EventTwistListener(game), this);

        getLogger().info("Starting world pre-generation...");
        game.getWorldManager().pregenerateWorld();

        getLogger().info("UHC Event plugin enabled! Use /uhc start");
    }

    @Override
    public void onDisable() {
        if (game != null) {
            if (game.isGameRunning()) {
                game.stopGame();
            }
            game.reloadGame();
        }

        if (scoreboardManager != null) {
            scoreboardManager.deleteAllBoards();
        }

        getLogger().info("UHC Event plugin disabled.");
    }

    public Game getGame() {
        return game;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }
}