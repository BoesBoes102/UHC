package com.boes.uhc.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.annotation.Description;
import org.bukkit.entity.Player;
import org.bukkit.ChatColor;

import com.boes.uhc.game.Game;

@CommandAlias("uhc")
public class UHCCommands extends BaseCommand {
    private final Game game;

    public UHCCommands(Game game) {
        this.game = game;
    }

    @Subcommand("start")
    @Description("Start the UHC game")
    @CommandPermission("uhc.admin")
    public void onStart(Player player) {
        if (game.isGameRunning()) {
            player.sendMessage(ChatColor.RED + "A game is already running!");
            return;
        }

        game.startGame();
        player.sendMessage(ChatColor.GREEN + "UHC game started!");
    }

    @Subcommand("stop")
    @Description("Stop the UHC game")
    @CommandPermission("uhc.admin")
    public void onStop(Player player) {
        if (!game.isGameRunning()) {
            player.sendMessage(ChatColor.RED + "No game is running!");
            return;
        }

        game.stopGame();
        player.sendMessage(ChatColor.GREEN + "UHC game stopped!");
    }

    @Subcommand("reload")
    @Description("Reload the UHC game")
    @CommandPermission("uhc.admin")
    public void onReload(Player player) {
        game.reloadGame();
        player.sendMessage(ChatColor.GREEN + "UHC game reloaded!");
    }

    @Subcommand("status")
    @Description("Check the current game status")
    public void onStatus(Player player) {
        if (game.isGameRunning()) {
            player.sendMessage(ChatColor.YELLOW + "Game Status: " + ChatColor.GREEN + game.getState().getDisplayName());
        } else {
            player.sendMessage(ChatColor.YELLOW + "Game Status: " + ChatColor.RED + "Stopped");
        }
    }

    @Subcommand("spectate")
    @Description("Start spectating the UHC game")
    public void onSpectate(Player player) {
        if (!game.isGameRunning()) {
            player.sendMessage(ChatColor.RED + "No game is currently running!");
            return;
        }

        if (game.isSpectator(player)) {
            player.sendMessage(ChatColor.RED + "You are already spectating!");
            return;
        }

        game.makeSpectator(player);
        player.sendMessage(ChatColor.GREEN + "You are now spectating the game!");
    }

    @Subcommand("leave")
    @Description("Leave the UHC game as a spectator")
    public void onLeave(Player player) {
        if (!game.isSpectator(player)) {
            player.sendMessage(ChatColor.RED + "You are not spectating!");
            return;
        }

        game.playerLeftGame(player);
        player.sendMessage(ChatColor.GREEN + "You have left the game!");
    }
}