package com.boes.uhc.game;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.entity.Player;

public enum Kit {
    LUMBER("Lumber", "§c🪓 Lumber"),
    MINER("Miner", "§b⛏️ Miner"),
    REDSTONER("Redstoner", "§d✨ Redstoner"),
    ENCHANTER("Enchanter", "§6🪄 Enchanter"),
    ;

    private final String name;
    private final String displayName;

    Kit(String name, String displayName) {
        this.name = name;
        this.displayName = displayName;
    }

    public String getName() {
        return name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void applyKit(Player player) {
        PlayerInventory inv = player.getInventory();
        inv.clear();
        inv.addItem(new ItemStack(Material.COOKED_BEEF, 16));
        ItemStack axe = new ItemStack(Material.IRON_AXE);
        axe.addEnchantment(Enchantment.EFFICIENCY, 4);
        axe.addEnchantment(Enchantment.UNBREAKING, 3);
        ItemStack pickaxe = new ItemStack(Material.IRON_PICKAXE);
        pickaxe.addEnchantment(Enchantment.EFFICIENCY, 3);
        pickaxe.addEnchantment(Enchantment.UNBREAKING, 2);
        switch (this) {
            case LUMBER:
                inv.addItem(pickaxe);
                ItemStack axelumber = new ItemStack(Material.IRON_AXE);
                axelumber.addEnchantment(Enchantment.EFFICIENCY, 4);
                axelumber.addEnchantment(Enchantment.UNBREAKING, 3);
                inv.addItem(axelumber);
                break;

            case MINER:
                ItemStack pickaxeminer = new ItemStack(Material.IRON_PICKAXE);
                pickaxeminer.addEnchantment(Enchantment.EFFICIENCY, 4);
                pickaxeminer.addEnchantment(Enchantment.UNBREAKING, 3);
                inv.addItem(pickaxeminer);
                inv.addItem(axe);
                inv.addItem(new ItemStack(Material.WATER_BUCKET, 1));
                break;

            case REDSTONER:
                inv.addItem(pickaxe);
                inv.addItem(axe);
                inv.addItem(new ItemStack(Material.POINTED_DRIPSTONE, 8));
                inv.addItem(new ItemStack(Material.SLIME_BLOCK, 8));
                inv.addItem(new ItemStack(Material.STICKY_PISTON, 8));
                inv.addItem(new ItemStack(Material.HONEY_BLOCK, 8));
                break;

            case ENCHANTER:
                inv.addItem(pickaxe);
                inv.addItem(axe);
                inv.addItem(new ItemStack(Material.ENCHANTING_TABLE));
                inv.addItem(new ItemStack(Material.EXPERIENCE_BOTTLE, 32));
                inv.addItem(new ItemStack(Material.BOOK , 16));
                break;

        }
    }

    public static Kit getNext(Kit current) {
        Kit[] kits = values();
        return kits[(current.ordinal() + 1) % kits.length];
    }
}