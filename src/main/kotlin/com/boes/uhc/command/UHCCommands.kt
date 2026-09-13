package com.boes.uhc.command

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Description
import co.aikar.commands.annotation.Subcommand
import com.boes.uhc.game.Game
import com.boes.uhc.util.Text
import com.boes.uhc.world.UhcWorldManager
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender

@CommandAlias("uhc")
class UHCCommands(
    private val game: Game,
    private val worldManager: UhcWorldManager,
) : BaseCommand() {

    @Default
    @Subcommand("status")
    @Description("Show the current game status")
    fun onStatus(sender: CommandSender) {
        sender.sendMessage(
            Text.message(
                Component.text("Phase: ", NamedTextColor.GRAY)
                    .append(Component.text(game.phase.displayName, NamedTextColor.WHITE))
            )
        )
        if (!game.isActive) {
            sender.sendMessage(Text.info("World ready: " + worldManager.ready))
            return
        }
        sender.sendMessage(Text.info("Players left: " + game.participants.aliveCount()))
        sender.sendMessage(Text.info("Border: " + game.border.currentSize))
        sender.sendMessage(Text.info("Elapsed: " + Text.clock(game.elapsedSeconds)))
    }

    @Subcommand("start")
    @Description("Start a UHC game")
    @CommandPermission("uhc.admin")
    fun onStart(sender: CommandSender) {
        val failure = game.start()
        if (failure != null) {
            sender.sendMessage(Text.error(failure))
            return
        }
        sender.sendMessage(Text.success("Starting the UHC."))
    }

    @Subcommand("stop")
    @Description("Stop the running game and restore everyone")
    @CommandPermission("uhc.admin")
    fun onStop(sender: CommandSender) {
        if (!game.isActive) {
            sender.sendMessage(Text.error("No game is running."))
            return
        }
        game.abort()
        sender.sendMessage(Text.success("Game stopped."))
    }

    @Subcommand("regenerate")
    @Description("Delete the UHC world and generate a fresh one")
    @CommandPermission("uhc.admin")
    fun onRegenerate(sender: CommandSender) {
        if (game.isActive) {
            sender.sendMessage(Text.error("Stop the running game first."))
            return
        }
        worldManager.reset()
        sender.sendMessage(Text.success("Regenerating the UHC world in the background."))
    }
}
