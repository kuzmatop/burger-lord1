package com.burgerlord;

import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Добыча в городе. tier 0 — еда и мелочь, 1 — снаряжение, 2 — сейфы (алмазы, жемчуг, стержни). */
public final class CityLoot {
    private CityLoot() {}

    private static void add(Container c, RandomSource r, Item item, int min, int max) {
        int slot = r.nextInt(c.getContainerSize());
        for (int tries = 0; tries < 6 && !c.getItem(slot).isEmpty(); tries++) slot = r.nextInt(c.getContainerSize());
        c.setItem(slot, new ItemStack(item, min + r.nextInt(max - min + 1)));
    }

    public static void fill(Container c, int tier, RandomSource r) {
        add(c, r, ModItems.COIN.get(), 1, 4 + tier * 6);
        add(c, r, Items.BREAD, 2, 5);
        add(c, r, Items.COOKED_BEEF, 2, 6);
        if (r.nextInt(3) == 0) add(c, r, ModItems.CREAM_PIE.get(), 1, 2);
        if (r.nextInt(4) == 0) add(c, r, ModItems.ENERGY_DRINK.get(), 1, 2);
        if (r.nextInt(5) == 0) add(c, r, ModItems.HEADACHE_PILL.get(), 1, 2);
        add(c, r, Items.COAL, 3, 8);
        add(c, r, Items.APPLE, 1, 4);
        if (tier >= 1) {
            add(c, r, Items.IRON_INGOT, 2, 7);
            add(c, r, Items.GOLD_INGOT, 1, 4);
            add(c, r, Items.REDSTONE, 3, 9);
            add(c, r, Items.LAPIS_LAZULI, 2, 7);
            add(c, r, Items.ARROW, 8, 24);
            add(c, r, Items.BOOK, 1, 3);
            if (r.nextInt(3) == 0) add(c, r, Items.IRON_SWORD, 1, 1);
            if (r.nextInt(3) == 0) add(c, r, Items.IRON_CHESTPLATE, 1, 1);
            if (r.nextInt(3) == 0) add(c, r, Items.BUCKET, 1, 1);
            if (r.nextInt(4) == 0) add(c, r, Items.SHIELD, 1, 1);
            if (r.nextInt(4) == 0) add(c, r, Items.FLINT_AND_STEEL, 1, 1);
            if (r.nextInt(4) == 0) add(c, r, Items.BOW, 1, 1);
            add(c, r, Items.STRING, 2, 6);
        }
        if (tier >= 2) {
            add(c, r, Items.DIAMOND, 1, 3);
            add(c, r, Items.EMERALD, 2, 6);
            add(c, r, Items.GOLDEN_APPLE, 1, 2);
            add(c, r, Items.OBSIDIAN, 4, 10);
            add(c, r, Items.ENDER_PEARL, 1, 3);
            add(c, r, Items.EXPERIENCE_BOTTLE, 3, 8);
            if (r.nextInt(2) == 0) add(c, r, Items.BLAZE_ROD, 1, 2);
            add(c, r, ModItems.FAMILY_BUCKET.get(), 1, 1);
        }
    }
}
