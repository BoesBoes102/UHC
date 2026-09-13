package com.boes.uhc.phase

import com.boes.uhc.config.UHCConfig
import com.boes.uhc.game.Game
import com.boes.uhc.game.GamePhase
import com.boes.uhc.item.GuideBook
import com.boes.uhc.kit.Kit
import com.boes.uhc.kit.KitMenu
import com.boes.uhc.util.Tasks
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.title.Title
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import java.time.Duration

class StartSequence(
    plugin: Plugin,
    private val config: UHCConfig,
    private val game: Game,
) {

    private val tasks = Tasks(plugin)

    fun begin() {
        openKitSelection()
    }

    fun cancel() {
        tasks.cancelAll()
    }

    fun reapply(player: Player) {
        if (game.phase != GamePhase.KIT_SELECTION) return
        player.addPotionEffect(blindness())
        KitMenu.open(player, game.participants[player]?.selectedKit)
    }

    private fun openKitSelection() {
        game.enterPhase(GamePhase.KIT_SELECTION)

        game.competitors().forEach { player ->
            player.addPotionEffect(blindness())
            player.showTitle(
                Title.title(
                    Component.text("Choose your kit", NamedTextColor.GOLD, TextDecoration.BOLD),
                    Component.text("You cannot move until the game starts", NamedTextColor.GRAY),
                    Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(3), Duration.ofMillis(500)),
                )
            )
            giveGuideBooks(player)
            KitMenu.open(player, game.participants[player]?.selectedKit)
        }

        var remaining = config.kitSelectionSeconds
        tasks.everySecond {
            remaining--
            game.competitors().forEach { player ->
                player.sendActionBar(
                    Component.text("Kit selection ends in ", NamedTextColor.GRAY)
                        .append(Component.text(remaining.toString() + "s", NamedTextColor.GOLD))
                )
            }
            if (remaining > 0) return@everySecond

            tasks.cancelAll()
            handOutKits()
        }
    }

    private fun handOutKits() {
        game.enterPhase(GamePhase.RELEASE)

        game.competitors().forEach { player ->
            val participant = game.participants[player]
            val kit = participant?.selectedKit ?: Kit.DEFAULT
            participant?.selectedKit = kit

            player.closeInventory()
            player.removePotionEffect(PotionEffectType.BLINDNESS)
            kit.give(player)
            player.playSound(player.location, Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.4f)
            player.sendActionBar(
                Component.text("You received the ", NamedTextColor.GRAY)
                    .append(Component.text(kit.displayName, kit.color))
                    .append(Component.text(" kit", NamedTextColor.GRAY))
            )
        }

        runReleaseCountdown()
    }

    private fun runReleaseCountdown() {
        var remaining = config.releaseCooldownSeconds
        showCountdown(remaining)

        tasks.everySecond {
            remaining--
            if (remaining > 0) {
                showCountdown(remaining)
                return@everySecond
            }

            tasks.cancelAll()
            game.competitors().forEach { player ->
                player.showTitle(
                    Title.title(
                        Component.text("GO", NamedTextColor.GREEN, TextDecoration.BOLD),
                        Component.empty(),
                        Title.Times.times(Duration.ZERO, Duration.ofSeconds(1), Duration.ofMillis(300)),
                    )
                )
                player.playSound(player.location, Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1.6f)
            }
            game.beginRunning()
        }
    }

    private fun showCountdown(remaining: Int) {
        game.competitors().forEach { player: Player ->
            player.showTitle(
                Title.title(
                    Component.text(remaining.toString(), NamedTextColor.RED, TextDecoration.BOLD),
                    Component.text("Look around, you cannot move yet", NamedTextColor.GRAY),
                    Title.Times.times(Duration.ZERO, Duration.ofMillis(1100), Duration.ZERO),
                )
            )
            player.playSound(player.location, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f)
        }
    }

    private fun giveGuideBooks(player: Player) {
        player.inventory.setItem(8, game.guideBooks.create(GuideBook.RECIPES))
    }

    private fun blindness(): PotionEffect = PotionEffect(
        PotionEffectType.BLINDNESS,
        PotionEffect.INFINITE_DURATION,
        0,
        false,
        false,
        false,
    )
}
