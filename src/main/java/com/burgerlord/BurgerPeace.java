package com.burgerlord;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Перемирие с Артемкой и его свитой: еда задабривает (ПКМ по мобу) и подманивает (держишь в руке). */
public final class BurgerPeace {
    private BurgerPeace() {}

    private static final Map<UUID, Long> UNTIL = new HashMap<>();

    public static void appease(Player p, long untilGameTime) {
        UNTIL.put(p.getUUID(), untilGameTime);
    }

    public static boolean isAppeased(Player p) {
        Long u = UNTIL.get(p.getUUID());
        return u != null && p.level().getGameTime() < u;
    }

    public static void clear(Player p) {
        UNTIL.remove(p.getUUID());
    }

    public static boolean isLure(ItemStack stack) {
        return stack.getItem() instanceof McFoodItem;
    }

    /** Ближайший игрок с едой Артемки в руке (его можно подманить). */
    public static Player findLurer(LivingEntity mob, double range) {
        Player best = null;
        double bestD = range * range;
        for (Player p : mob.level().players()) {
            if (p.isSpectator() || !p.isAlive()) continue;
            if (!isLure(p.getMainHandItem()) && !isLure(p.getOffhandItem())) continue;
            double d = mob.distanceToSqr(p);
            if (d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }
}
