package com.boes.uhc.game;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Player;

public class PlayerData {
    private final String playerName;
    private Location originalLocation;
    private ItemStack[] originalInventory;
    private ItemStack[] originalArmor;
    private float originalHealth;
    private int originalLevel;
    private Kit selectedKit;
    private boolean isAlive = true;
    private boolean isSpectator = false;

    public PlayerData(Player player) {
        this.playerName = player.getName();
        this.originalLocation = player.getLocation().clone();
        this.originalInventory = player.getInventory().getContents().clone();
        this.originalArmor = player.getInventory().getArmorContents().clone();
        this.originalHealth = (float) player.getHealth();
        this.originalLevel = player.getLevel();
        this.selectedKit = Kit.MINER;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Location getOriginalLocation() {
        return originalLocation;
    }

    public ItemStack[] getOriginalInventory() {
        return originalInventory;
    }

    public ItemStack[] getOriginalArmor() {
        return originalArmor;
    }

    public float getOriginalHealth() {
        return originalHealth;
    }

    public int getOriginalLevel() {
        return originalLevel;
    }

    public Kit getSelectedKit() {
        return selectedKit;
    }

    public void setSelectedKit(Kit kit) {
        this.selectedKit = kit;
    }

    public void restorePlayer(Player player) {
        player.getInventory().setContents(originalInventory);
        player.getInventory().setArmorContents(originalArmor);
        player.setHealth(originalHealth);
        player.setLevel(originalLevel);
        player.teleport(originalLocation);
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }

    public boolean isSpectator() {
        return isSpectator;
    }

    public void setSpectator(boolean spectator) {
        isSpectator = spectator;
    }
}