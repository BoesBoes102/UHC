package com.boes.uhc.game

import com.boes.uhc.config.UHCConfig
import com.boes.uhc.item.GoldenHead
import com.boes.uhc.item.GuideBooks
import com.boes.uhc.phase.StartSequence
import com.boes.uhc.recipe.CustomRecipeRegistry
import com.boes.uhc.ui.ScoreboardState
import com.boes.uhc.ui.UhcScoreboard
import com.boes.uhc.util.Tasks
import com.boes.uhc.util.Text
import com.boes.uhc.world.SpawnScatter
import com.boes.uhc.world.UhcWorldManager
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.title.Title
import org.bukkit.Bukkit
import org.bukkit.Difficulty
import org.bukkit.GameRules
import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.World
import org.bukkit.entity.Monster
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin
import java.time.Duration
import java.util.UUID

class Game(
    private val plugin: Plugin,
    val config: UHCConfig,
    private val worldManager: UhcWorldManager,
) {

    val participants = ParticipantRegistry()
    val goldenHead = GoldenHead(plugin, config)
    val guideBooks = GuideBooks(plugin)
    val customRecipes = CustomRecipeRegistry(plugin, goldenHead)
    val grace = GracePeriod(plugin, config)
    val border = BorderController(plugin, config)

    private val scoreboard = UhcScoreboard()
    private val scatter = SpawnScatter(plugin, config)
    private val startSequence = StartSequence(plugin, config, this)
    private val rejoins = RejoinTracker(plugin, config, this)
    private val tasks = Tasks(plugin)
    private val pendingRestores = mutableMapOf<UUID, PlayerSnapshot>()
    private var finishing = false

    var phase: GamePhase = GamePhase.IDLE
        private set

    private var startedAtMillis: Long = 0

    val world: World? get() = worldManager.world

    val isActive: Boolean get() = phase.isActive

    val elapsedSeconds: Int
        get() = if (startedAtMillis == 0L) 0 else ((System.currentTimeMillis() - startedAtMillis) / 1000).toInt()

    fun isCompetitor(player: Player): Boolean = participants[player]?.let { it.isCompetitor && it.alive } == true

    fun competitors(): List<Player> = participants.onlineAlivePlayers().filter { participants[it]?.isCompetitor == true }

    fun start(): String? {
        if (isActive) return "A game is already running."
        val gameWorld = world ?: return "The UHC world is not loaded yet."
        val players = Bukkit.getOnlinePlayers().toList()
        if (players.size < 2) return "You need at least 2 players online to start a game."

        prepareWorldForStart(gameWorld)
        enterPhase(GamePhase.PREPARING)
        players.forEach { player ->
            participants.register(
                Participant(player.uniqueId, player.name, PlayerSnapshot.capture(player), ParticipantRole.COMPETITOR)
            )
            PlayerReset.wipe(player)
            player.isInvulnerable = true
            scoreboard.attach(player)
        }

        announce(Text.message(Component.text("Scattering " + players.size + " players...", NamedTextColor.GRAY)))
        scatter.scatter(gameWorld, players.size) { locations ->
            val assignments = competitors().zip(locations)
            forEachWithTeleportInterval(assignments, { (player, location) ->
                if (player.isOnline) player.teleport(location)
            }) {
                if (phase != GamePhase.PREPARING) return@forEachWithTeleportInterval
                startScoreboardLoop()
                startSequence.begin()
            }
        }
        return null
    }

    internal fun enterPhase(next: GamePhase) {
        phase = next
    }

    internal fun beginRunning() {
        enterPhase(GamePhase.RUNNING)
        startedAtMillis = System.currentTimeMillis()
        competitors().forEach { it.isInvulnerable = false }

        world?.let { border.start(it, ::announce) }
        grace.start(participants.onlinePlayers(), ::announce) {
            world?.setGameRule(GameRules.LOCATOR_BAR, true)
        }

        announce(Text.message(Component.text("The game has started. Good luck.", NamedTextColor.GREEN)))
        checkWinCondition()
    }

    private fun prepareWorldForStart(gameWorld: World) {
        gameWorld.time = 1000L
        gameWorld.difficulty = Difficulty.HARD
        gameWorld.setGameRule(GameRules.LOCATOR_BAR, false)
        gameWorld.entities.filterIsInstance<Monster>().forEach { it.remove() }
    }

    fun addLateSpectator(player: Player) {
        if (!isActive || participants[player] != null) return
        val gameWorld = world ?: return

        participants.register(
            Participant(player.uniqueId, player.name, PlayerSnapshot.capture(player), ParticipantRole.SPECTATOR)
        )
        PlayerReset.wipe(player)
        PlayerReset.toSpectator(player)
        player.teleport(gameWorld.spawnLocation)
        scoreboard.attach(player)
        grace.show(player)
        player.sendMessage(Text.info("A UHC game is in progress, you joined as a spectator."))
    }

    fun eliminate(participant: Participant, at: Location?, reason: Component) {
        if (!participant.alive) return
        participant.eliminate()

        at?.world?.strikeLightningEffect(at)
        announce(reason)

        Bukkit.getPlayer(participant.uuid)?.let { player ->
            if (!player.isDead) PlayerReset.toSpectator(player)
            player.sendMessage(Text.error("You were eliminated. You are now spectating."))
        }
        checkWinCondition()
    }

    fun checkWinCondition() {
        if (phase != GamePhase.RUNNING) return
        val remaining = participants.alive()
        if (remaining.size > 1) return
        end(remaining.firstOrNull())
    }

    fun end(winner: Participant?) {
        if (phase == GamePhase.ENDING || phase == GamePhase.IDLE) return
        enterPhase(GamePhase.ENDING)

        startSequence.cancel()
        border.stop()
        grace.stop()
        rejoins.cancelAll()

        announceWinner(winner)
        startCloseCountdown()
    }

    private fun startCloseCountdown() {
        var remaining = config.restoreDelaySeconds
        announce(Text.message(Component.text("The world will close in " + remaining + " seconds.", NamedTextColor.YELLOW)))
        tasks.everySecond {
            remaining--
            if (remaining <= 0) {
                tasks.cancelAll()
                finish()
                return@everySecond
            }
            if (remaining % 10 == 0) {
                announce(Text.message(Component.text("The world will close in " + remaining + " seconds.", NamedTextColor.YELLOW)))
            }
        }
    }

    fun abort() {
        if (!isActive) return
        enterPhase(GamePhase.ENDING)
        startSequence.cancel()
        border.stop()
        grace.stop()
        rejoins.cancelAll()
        announce(Text.message(Component.text("The game was stopped by an administrator.", NamedTextColor.RED)))
        finish()
    }

    fun shutdown() {
        startSequence.cancel()
        border.stop()
        grace.stop()
        rejoins.cancelAll()
        tasks.cancelAll()
        restoreEveryone()
        scoreboard.detachAll()
        participants.clear()
        pendingRestores.clear()
        enterPhase(GamePhase.IDLE)
    }

    fun consumePendingRestore(player: Player): Boolean {
        val snapshot = pendingRestores.remove(player.uniqueId) ?: return false
        snapshot.restore(player)
        player.sendMessage(Text.info("Your pre-game state has been restored."))
        return true
    }

    fun onQuit(player: Player) {
        scoreboard.detach(player)
        grace.hide(player)
        val participant = participants[player] ?: return
        if (isActive) rejoins.onQuit(participant, player)
    }

    fun onJoin(player: Player): Boolean {
        val participant = participants[player] ?: return false
        rejoins.onJoin(participant)
        scoreboard.attach(player)
        grace.show(player)
        if (!participant.alive) {
            player.inventory.clear()
            player.inventory.armorContents = arrayOfNulls(4)
            PlayerReset.toSpectator(player)
        } else if (participant.isCompetitor) {
            startSequence.reapply(player)
        }
        return true
    }

    fun announce(message: Component) {
        Bukkit.getServer().sendMessage(message)
    }

    fun scoreboardState(): ScoreboardState = ScoreboardState(
        borderSize = border.currentSize,
        playersLeft = participants.aliveCount(),
        elapsedSeconds = elapsedSeconds,
    )

    private fun startScoreboardLoop() {
        tasks.everySecond { scoreboard.render(scoreboardState()) }
    }

    private fun announceWinner(winner: Participant?) {
        val headline = if (winner != null) {
            Component.text(winner.name, NamedTextColor.GOLD, TextDecoration.BOLD)
                .append(Component.text(" wins the UHC!", NamedTextColor.YELLOW))
        } else {
            Component.text("Nobody survived the UHC.", NamedTextColor.YELLOW)
        }
        announce(Text.message(headline))

        val title = Title.title(
            if (winner != null) {
                Component.text(winner.name, NamedTextColor.GOLD, TextDecoration.BOLD)
            } else {
                Component.text("No winner", NamedTextColor.GRAY)
            },
            if (winner != null) {
                Component.text("Winner", NamedTextColor.YELLOW)
            } else {
                Component.text("Everyone died", NamedTextColor.GRAY)
            },
            Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(6), Duration.ofSeconds(1)),
        )
        Bukkit.getOnlinePlayers().forEach {
            it.showTitle(title)
            it.playSound(it.location, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f)
        }
    }

    private fun finish() {
        if (finishing) return
        finishing = true
        tasks.cancelAll()
        restoreEveryonePaced {
            scoreboard.detachAll()
            participants.clear()
            startedAtMillis = 0
            finishing = false
            enterPhase(GamePhase.IDLE)
            worldManager.reset()
        }
    }

    private fun restoreEveryone() {
        participants.all().forEach { participant ->
            val player = Bukkit.getPlayer(participant.uuid)
            if (player != null) {
                participant.snapshot.restore(player)
            } else {
                pendingRestores[participant.uuid] = participant.snapshot
            }
        }
    }

    private fun restoreEveryonePaced(onComplete: () -> Unit) {
        val restoring = participants.all().mapNotNull { participant ->
            val player = Bukkit.getPlayer(participant.uuid)
            if (player == null) {
                pendingRestores[participant.uuid] = participant.snapshot
                null
            } else {
                participant to player
            }
        }

        forEachWithTeleportInterval(restoring, { (participant, player) ->
            if (player.isOnline) {
                participant.snapshot.restore(player)
            } else {
                pendingRestores[participant.uuid] = participant.snapshot
            }
        }, onComplete)
    }

    private fun <T> forEachWithTeleportInterval(
        entries: List<T>,
        action: (T) -> Unit,
        onComplete: () -> Unit,
    ) {
        fun process(index: Int) {
            if (index >= entries.size) {
                onComplete()
                return
            }

            action(entries[index])
            if (index == entries.lastIndex) {
                onComplete()
            } else {
                tasks.later(config.teleportIntervalTicks) { process(index + 1) }
            }
        }

        process(0)
    }
}
