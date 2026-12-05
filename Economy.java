package com.example.grimvegas;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Алмазы как валюта. */
public final class Economy {
    private Economy() {}

    public static int count(Player p) {
        int n = 0;
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.DIAMOND)) n += s.getCount();
        }
        return n;
    }

    public static boolean take(Player p, int amount) {
        if (amount <= 0) return true;
        if (count(p) < amount) return false;
        int left = amount;
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.DIAMOND)) {
                int d = Math.min(left, s.getCount());
                s.shrink(d);
                left -= d;
            }
        }
        return true;
    }

    public static void give(Player p, ItemStack s) {
        p.getInventory().add(s);
        if (!s.isEmpty()) p.drop(s, false);
    }

    public static void giveDiamonds(Player p, int amount) {
        int left = amount;
        while (left > 0) {
            int c = Math.min(64, left);
            give(p, new ItemStack(Items.DIAMOND, c));
            left -= c;
        }
    }
}
