package com.burgerlord;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;

/** Уровень розыска в стиле GTA (0..5 звёзд). */
public final class WantedSystem {
    private static final Map<UUID, Integer> STARS = new HashMap<>();
    private static final Map<UUID, Long> LAST_CRIME = new HashMap<>();
    private WantedSystem() {}

    public static int get(Player p) { return STARS.getOrDefault(p.getUUID(), 0); }
    public static void set(Player p, int v) {
        if (v <= 0) STARS.remove(p.getUUID()); else STARS.put(p.getUUID(), Math.min(5, v));
    }
    public static void clear(Player p) { STARS.remove(p.getUUID()); LAST_CRIME.remove(p.getUUID()); }
    public static void crime(Player p, int stars, long gameTime) {
        set(p, get(p) + stars);
        LAST_CRIME.put(p.getUUID(), gameTime);
    }
    public static long lastCrime(Player p) { return LAST_CRIME.getOrDefault(p.getUUID(), -100000L); }
    public static String starsText(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) sb.append(i < n ? "\u2605" : "\u2606");
        return sb.toString();
    }
}
