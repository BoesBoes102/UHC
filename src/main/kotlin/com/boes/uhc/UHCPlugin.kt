package com.boes.uhc

import co.aikar.commands.PaperCommandManager
import com.boes.uhc.command.UHCCommands
import com.boes.uhc.config.UHCConfig
import com.boes.uhc.game.Game
import com.boes.uhc.listener.ChatListener
import com.boes.uhc.listener.CombatListener
import com.boes.uhc.listener.ConnectionListener
import com.boes.uhc.listener.DeathListener
import com.boes.uhc.listener.DimensionListener
import com.boes.uhc.listener.ExperienceListener
import com.boes.uhc.listener.FreezeListener
import com.boes.uhc.listener.GoldenHeadListener
import com.boes.uhc.listener.GuideBookListener
import com.boes.uhc.listener.KitMenuListener
import com.boes.uhc.listener.ModifierListener
import com.boes.uhc.world.UhcWorldManager
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin

class UHCPlugin : JavaPlugin() {

    private lateinit var worldManager: UhcWorldManager
    private lateinit var game: Game
    private var commandManager: PaperCommandManager? = null

    override fun onEnable() {
        saveDefaultConfig()

        val settings = UHCConfig(config)
        worldManager = UhcWorldManager(this, settings)
        game = Game(this, settings, worldManager)

        registerCommands()
        registerListeners()
        game.customRecipes.registerBukkitRecipes()

        worldManager.prepare()
        logger.info("UHC ready. Use /uhc start to begin a game.")
    }

    override fun onDisable() {
        game.shutdown()
        worldManager.shutdown()
        commandManager?.unregisterCommands()
        logger.info("UHC disabled.")
    }

    private fun registerCommands() {
        commandManager = PaperCommandManager(this).also {
            it.registerCommand(UHCCommands(game, worldManager))
        }
    }

    private fun registerListeners() {
        val listeners = listOf<Listener>(
            ConnectionListener(this, game),
            FreezeListener(game),
            KitMenuListener(this, game),
            GuideBookListener(game, game.guideBooks),
            DeathListener(this, game),
            DimensionListener(),
            ExperienceListener(game),
            GoldenHeadListener(game),
            ChatListener(game),
            CombatListener(game),
            ModifierListener(this, game),
        )
        listeners.forEach { server.pluginManager.registerEvents(it, this) }
    }
}
