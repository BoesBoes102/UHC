package com.boes.uhc.listeners;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import com.boes.uhc.game.Game;
import com.boes.uhc.game.Kit;
import com.boes.uhc.game.GameState;
import com.boes.uhc.game.ScoreboardManager;

public class GameListener implements Listener {
    private final Game game;
    private final ScoreboardManager scoreboardManager;

    public GameListener(Game game, ScoreboardManager scoreboardManager) {
        this.game = game;
        this.scoreboardManager = scoreboardManager;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (!game.isGameRunning() || game.getState() != GameState.COUNTDOWN) {
            return;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() != Material.NETHER_STAR) {
            return;
        }

        if (!event.getAction().isRightClick()) {
            return;
        }

        event.setCancelled(true);

        Kit currentKit = game.getPlayerKit(player);
        Kit nextKit = Kit.getNext(currentKit);

        game.setPlayerKit(player, nextKit);

        player.sendTitle("§6" + nextKit.getDisplayName(), "", 0, 20, 0);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1f);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();

        if (game.isPlayerInGame(player)) {
            scoreboardManager.deleteBoard(player);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        if (game.getGameWorld() != null && player.getWorld() == game.getGameWorld() && game.isPlayerInGame(player)) {
            event.setDeathMessage(null);
            game.playerDied(player);
            player.sendMessage("§cYou have been eliminated! You are now spectating the game.");
            scoreboardManager.updateAllBoards();
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if (game.getGameWorld() != null && player.getWorld() == game.getGameWorld()) {
            if (game.isSpectator(player)) {
                event.setRespawnLocation(game.getGameWorld().getSpawnLocation());
                player.setGameMode(GameMode.SPECTATOR);
            } else {
                event.setRespawnLocation(game.getGameWorld().getSpawnLocation());
            }
        }
    }
}