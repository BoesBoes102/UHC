package com.boes.uhc.game;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.WorldCreator;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.logging.Level;

public class WorldManager {
    private final JavaPlugin plugin;
    private final String worldName = "uhc_world";
    private boolean isPreGenerating = false;

    public void pregenerateWorld() {
        if (isPreGenerating) {
            plugin.getLogger().log(Level.WARNING, "World pre-generation already in progress!");
            return;
        }

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            isPreGenerating = true;
            plugin.getLogger().log(Level.INFO, "Starting world pre-generation for: " + worldName);

            try {
                World world = Bukkit.getWorld(worldName);
                if (world == null) {
                    world = new WorldCreator(worldName)
                            .environment(World.Environment.NORMAL)
                            .createWorld();
                }

                if (world == null) {
                    plugin.getLogger().log(Level.SEVERE, "Failed to create world: " + worldName);
                    isPreGenerating = false;
                    return;
                }

                int borderSize = plugin.getConfig().getInt("world-border.initial-size", 1000);

                WorldBorder border = world.getWorldBorder();
                border.setCenter(world.getSpawnLocation().getX(), world.getSpawnLocation().getZ());
                border.setSize(borderSize);

                generateChunksInBorder(world, borderSize);

                plugin.getLogger().log(Level.INFO, "World pre-generation completed!");

            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Error pre-generating world", e);
            } finally {
                isPreGenerating = false;
            }
        });
    }

    public WorldManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private void generateChunksInBorder(World world, int borderSize) {
        int centerX = 0;
        int centerZ = 0;
        int chunkRadius = borderSize / 32;
        long startTime = System.currentTimeMillis();
        int chunksGenerated = 0;

        for (int chunkX = -chunkRadius; chunkX <= chunkRadius; chunkX++) {
            for (int chunkZ = -chunkRadius; chunkZ <= chunkRadius; chunkZ++) {
                world.getChunkAt(centerX + chunkX, centerZ + chunkZ, true);
                chunksGenerated++;

                if (chunksGenerated % 100 == 0) {
                    plugin.getLogger().log(Level.INFO, "Generated " + chunksGenerated + " chunks...");
                }
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        plugin.getLogger().log(Level.INFO, "Pre-generation complete: " + chunksGenerated + 
                " chunks in " + (duration / 1000.0) + " seconds");
    }

    public void deleteWorld() {
        plugin.getLogger().log(Level.INFO, "Deleting world: " + worldName);

        World world = Bukkit.getWorld(worldName);
        if (world != null) {
            Bukkit.unloadWorld(world, false);
        }

        File worldFolder = new File(Bukkit.getWorldContainer(), worldName);
        if (worldFolder.exists()) {
            deleteFolder(worldFolder);
            plugin.getLogger().log(Level.INFO, "World deleted successfully!");
        }
    }

    private void deleteFolder(File folder) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteFolder(file);
                } else {
                    if (!file.delete()) {
                        plugin.getLogger().log(Level.WARNING, "Failed to delete file: " + file.getAbsolutePath());
                    }
                }
            }
        }

        if (!folder.delete()) {
            plugin.getLogger().log(Level.WARNING, "Failed to delete folder: " + folder.getAbsolutePath());
        }
    }

    public boolean isPreGenerating() {
        return isPreGenerating;
    }

    public String getWorldName() {
        return worldName;
    }
}