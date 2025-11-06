package com.boes.uhc.game;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.HashSet;

public class Game {
    private final JavaPlugin plugin;
    private final WorldManager worldManager;
    private ScoreboardManager scoreboardManager;
    private GameState state = GameState.STOPPED;
    private final Map<UUID, PlayerData> playerData = new HashMap<>();
    private World gameWorld;
    private BukkitTask countdownTask;
    private BukkitTask pvpTask;
    private BukkitTask borderTask;
    private BukkitTask scoreboardTask;
    private BukkitTask stopGameDelayTask;
    private final HashSet<UUID> spectators = new HashSet<>();

    private int countdownSeconds;
    private int pvpStartsIn;
    private int borderShrinkStartsIn;
    private double currentBorderSize;
    private boolean borderShrinking = false;
    private long borderShrinkStartTime = 0;

    private int initialBorderSize;
    private int finalBorderSize;
    private double borderShrinkSpeed;
    private int borderGracePeriod;
    private int pvpGracePeriod;
    private int countdownTime;

    public Game(JavaPlugin plugin) {
        this.plugin = plugin;
        this.worldManager = new WorldManager(plugin);
        loadConfig();
    }

    private void loadConfig() {
        FileConfiguration config = plugin.getConfig();
        initialBorderSize = config.getInt("world-border.initial-size", 1000);
        finalBorderSize = config.getInt("world-border.final-size", 50);
        borderShrinkSpeed = config.getDouble("world-border.shrink-speed", 0.5);
        borderGracePeriod = config.getInt("world-border.grace-period", 600);
        pvpGracePeriod = config.getInt("pvp.grace-period", 900);
        countdownTime = config.getInt("game.countdown", 10);
    }

    public void startGame() {
        if (state != GameState.STOPPED) {
            return;
        }

        String worldName = worldManager.getWorldName();
        gameWorld = Bukkit.getWorld(worldName);
        if (gameWorld == null) {
            gameWorld = new WorldCreator(worldName)
                    .environment(World.Environment.NORMAL)
                    .createWorld();
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            savePlayerData(player);
            teleportToGameWorld(player);
        }

        state = GameState.PRE_GAME;
        startCountdown();
    }

    private void savePlayerData(Player player) {
        PlayerData data = new PlayerData(player);
        playerData.put(player.getUniqueId(), data);
    }

    private void teleportToGameWorld(Player player) {
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setLevel(0);

        Location spawnLoc = getRandomSpawnLocation();
        player.teleport(spawnLoc);

        ItemStack netherStar = new ItemStack(Material.NETHER_STAR);
        player.getInventory().addItem(netherStar);
        player.sendMessage("&4Welcome to UHC!");
        player.sendMessage("&cYour goal: Be the last person alive!");
        player.sendMessage("&CcGood Luck");
    }

    private Location getRandomSpawnLocation() {
        Random random = new Random();
        int x = random.nextInt(initialBorderSize) - (initialBorderSize / 2);
        int z = random.nextInt(initialBorderSize) - (initialBorderSize / 2);
        int y = gameWorld.getHighestBlockYAt(x, z) + 1;
        return new Location(gameWorld, x + 0.5, y, z + 0.5);
    }

    private void startCountdown() {
        countdownSeconds = countdownTime;
        state = GameState.COUNTDOWN;

        countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : gameWorld.getPlayers()) {
                if (countdownSeconds > 0) {
                    player.sendTitle("§6" + countdownSeconds, "", 0, 20, 0);
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
                }
            }

            countdownSeconds--;

            if (countdownSeconds < 0) {
                countdownTask.cancel();
                startGamePhase();
            }
        }, 0L, 20L);
    }

    private void startGamePhase() {
        state = GameState.RUNNING;

        setupWorldBorder();

        startPvpTimer();

        startBorderTimer();

        startScoreboardUpdater();

        createScoreboardsForAllPlayers();

        for (Player player : gameWorld.getPlayers()) {
            player.sendTitle("§aGame Started!", "PvP in 15 minutes", 10, 40, 10);
        }
    }

    private void createScoreboardsForAllPlayers() {
        if (scoreboardManager != null) {
            for (Player player : gameWorld.getPlayers()) {
                scoreboardManager.createBoard(player);
            }
        }
    }

    private void setupWorldBorder() {
        WorldBorder border = gameWorld.getWorldBorder();
        border.setCenter(gameWorld.getSpawnLocation().getX(), gameWorld.getSpawnLocation().getZ());
        border.setSize(initialBorderSize);
        currentBorderSize = initialBorderSize;
        border.setWarningDistance(50);
        border.setDamageAmount(0.2);
        borderShrinking = false;
        borderShrinkStartsIn = borderGracePeriod;
    }

    private void startPvpTimer() {
        pvpStartsIn = pvpGracePeriod;

        pvpTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            pvpStartsIn--;

            if (pvpStartsIn % 60 == 0 && pvpStartsIn > 0) {
                int minutes = pvpStartsIn / 60;
                for (Player player : gameWorld.getPlayers()) {
                    player.sendActionBar("§6PvP enabled in " + minutes + " minute" + (minutes > 1 ? "s" : ""));
                }
            }

            if (pvpStartsIn <= 0) {
                pvpTask.cancel();
                enablePvp();
            }
        }, 0L, 20L);
    }

    private void enablePvp() {
        state = GameState.PVP_ENABLED;
        for (Player player : gameWorld.getPlayers()) {
            player.sendTitle("§c⚔ PvP Enabled!", "", 10, 40, 10);
        }
    }

    private void startBorderTimer() {
        borderTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            borderShrinkStartsIn--;

            if (borderShrinkStartsIn <= 0 && !borderShrinking) {
                borderShrinking = true;
                borderShrinkStartTime = System.currentTimeMillis();
            }

            if (borderShrinking) {
                WorldBorder border = gameWorld.getWorldBorder();
                double newSize = currentBorderSize - borderShrinkSpeed;

                if (newSize >= finalBorderSize) {
                    currentBorderSize = newSize;
                    border.setSize(newSize);
                } else {
                    border.setSize(finalBorderSize);
                    borderTask.cancel();
                }
            }
        }, 0L, 20L);
    }

    private void startScoreboardUpdater() {
        if (scoreboardManager == null) {
            return;
        }

        scoreboardTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            scoreboardManager.updateAllBoards();
        }, 0L, 20L);
    }

    public void stopGame() {
        if (state == GameState.STOPPED) {
            return;
        }

        if (countdownTask != null) countdownTask.cancel();
        if (pvpTask != null) pvpTask.cancel();
        if (borderTask != null) borderTask.cancel();
        if (scoreboardTask != null) scoreboardTask.cancel();

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendTitle("§4Game Stopped!", "Returning to lobby in 15 seconds...", 10, 40, 10);
        }

        state = GameState.STOPPED;

        if (stopGameDelayTask != null) {
            stopGameDelayTask.cancel();
        }

        stopGameDelayTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (UUID uuid : playerData.keySet()) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    playerData.get(uuid).restorePlayer(player);
                }
            }

            playerData.clear();
            spectators.clear();

            // Delete old world and pregenerate new one
            if (gameWorld != null) {
                worldManager.deleteWorld();
                worldManager.pregenerateWorld();
            }

            plugin.getLogger().info("Game cleanup completed! World deleted and new world pre-generation started.");
        }, 15 * 20L); // 15 seconds * 20 ticks per second
    }

    public void reloadGame() {
        stopGame();
        if (stopGameDelayTask != null) {
            stopGameDelayTask.cancel();
        }
    }

    public GameState getState() {
        return state;
    }

    public World getGameWorld() {
        return gameWorld;
    }

    public Kit getPlayerKit(Player player) {
        PlayerData data = playerData.get(player.getUniqueId());
        return data != null ? data.getSelectedKit() : Kit.MINER;
    }

    public void setPlayerKit(Player player, Kit kit) {
        PlayerData data = playerData.get(player.getUniqueId());
        if (data != null) {
            data.setSelectedKit(kit);
            kit.applyKit(player);
        }
    }

    public boolean isPlayerInGame(Player player) {
        return playerData.containsKey(player.getUniqueId());
    }

    public boolean isGameRunning() {
        return state != GameState.STOPPED;
    }

    public int getPvpStartsInSeconds() {
        return pvpStartsIn;
    }

    public int getCountdownSeconds() {
        return countdownSeconds;
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }

    public int getAlivePlayers() {
        int alive = 0;
        for (PlayerData data : playerData.values()) {
            if (data.isAlive()) {
                alive++;
            }
        }
        return alive;
    }

    public int getBorderShrinkStartsInSeconds() {
        return borderShrinkStartsIn;
    }

    public double getCurrentBorderSize() {
        return currentBorderSize;
    }

    public boolean isBorderShrinking() {
        return borderShrinking;
    }

    public long getBorderShrinkTimeRemaining() {
        if (!borderShrinking) {
            return 0;
        }
        double sizeDifference = currentBorderSize - finalBorderSize;
        double timeRemaining = sizeDifference / borderShrinkSpeed;
        return (long) timeRemaining;
    }

    public void playerDied(Player player) {
        PlayerData data = playerData.get(player.getUniqueId());
        if (data != null) {
            data.setAlive(false);
            data.setSpectator(true);
            spectators.add(player.getUniqueId());
            player.setGameMode(GameMode.SPECTATOR);
        }
    }

    public void playerLeftGame(Player player) {
        spectators.remove(player.getUniqueId());
        playerData.remove(player.getUniqueId());
    }

    public boolean isSpectator(Player player) {
        return spectators.contains(player.getUniqueId());
    }

    public void makeSpectator(Player player) {
        if (isPlayerInGame(player)) {
            spectators.add(player.getUniqueId());
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage("§eYou are now spectating the game. Use §6/uhc leave §eto return to the lobby.");
        }
    }

    public double getBorderShrinkSpeed() {
        return borderShrinkSpeed;
    }

    public int getFinalBorderSize() {
        return finalBorderSize;
    }

    public void setScoreboardManager(ScoreboardManager scoreboardManager) {
        this.scoreboardManager = scoreboardManager;
    }

    public WorldManager getWorldManager() {
        return worldManager;
    }
}