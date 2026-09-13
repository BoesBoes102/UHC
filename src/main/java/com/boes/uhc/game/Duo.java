package com.boes.uhc.game;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class Duo {
    private final Set<UUID> members = new HashSet<>();
    private final ChatColor color;

    public Duo(ChatColor color) {
        this.color = color;
    }

    public Duo() {
        this.color = getRandomColor();
    }

    private static ChatColor getRandomColor() {
        ChatColor[] colors = {
                ChatColor.RED, ChatColor.BLUE, ChatColor.GREEN, ChatColor.YELLOW,
                ChatColor.LIGHT_PURPLE, ChatColor.AQUA, ChatColor.WHITE, ChatColor.DARK_RED,
                ChatColor.DARK_BLUE, ChatColor.DARK_GREEN, ChatColor.DARK_AQUA, ChatColor.DARK_PURPLE,
                ChatColor.GOLD
        };
        return colors[new Random().nextInt(colors.length)];
    }

    public void addMember(UUID playerUUID) {
        members.add(playerUUID);
    }

    public void removeMember(UUID playerUUID) {
        members.remove(playerUUID);
    }

    public boolean hasMember(UUID playerUUID) {
        return members.contains(playerUUID);
    }

    public Set<UUID> getMembers() {
        return new HashSet<>(members);
    }

    public int getMemberCount() {
        return members.size();
    }

    public ChatColor getColor() {
        return color;
    }

    public String getColorName() {
        return color.name().replace('_', ' ');
    }
}
