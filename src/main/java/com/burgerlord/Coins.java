package com.burgerlord;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Бургер-монеты: подсчёт, выдача, списание. */
public final class Coins {
    private Coins() {}

    public static int count(Player p) {
        int n = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.is(ModItems.COIN.get())) n += s.getCount();
        }
        return n;
    }

    public static boolean take(Player p, int amount) {
        if (count(p) < amount) return false;
        int left = amount;
        for (int i = 0; i < p.getInventory().getContainerSize() && left > 0; i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (!s.is(ModItems.COIN.get())) continue;
            int t = Math.min(left, s.getCount());
            s.shrink(t);
            left -= t;
        }
        return true;
    }

    public static void give(Player p, int amount) {
        while (amount > 0) {
            int t = Math.min(64, amount);
            p.getInventory().placeItemBackInInventory(new ItemStack(ModItems.COIN.get(), t));
            amount -= t;
        }
    }
}
