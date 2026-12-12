package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

/** Где стоят города: детерминированно по сиду мира (как королевства). */
public final class CityLocator {
    public static final int CELL = 400;
    private CityLocator() {}

    public static BlockPos inCell(ServerLevel level, int cx, int cz) {
        RandomSource r = RandomSource.create((long) (level.getSeed() * 17L + (long) cx * 668265263L + (long) cz * 374761393L + 5L));
        boolean spawnCell = cx == 0 && cz == 0;
        if (!spawnCell && r.nextInt(100) >= 80) {
            return null;
        }
        int x;
        int z;
        if (spawnCell) {
            x = 110 + r.nextInt(80);     // город всегда недалеко от точки появления мира
            z = 110 + r.nextInt(80);
        } else {
            x = cx * CELL + 80 + r.nextInt(CELL - 160);
            z = cz * CELL + 80 + r.nextInt(CELL - 160);
        }
        BlockPos cand = new BlockPos(x, 0, z);
        BlockPos king = KingdomLocator.nearest(level, cand, 1);
        if (king != null) {
            double dx = king.getX() - x;
            double dz = king.getZ() - z;
            if (dx * dx + dz * dz < 190.0 * 190.0) {
                return null;
            }
        }
        return cand;
    }

    public static BlockPos nearest(ServerLevel level, BlockPos from, int cellRadius) {
        int pcx = Math.floorDiv(from.getX(), CELL);
        int pcz = Math.floorDiv(from.getZ(), CELL);
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -cellRadius; dx <= cellRadius; ++dx) {
            for (int dz = -cellRadius; dz <= cellRadius; ++dz) {
                BlockPos p = inCell(level, pcx + dx, pcz + dz);
                if (p == null) continue;
                double d = (double) (p.getX() - from.getX()) * (double) (p.getX() - from.getX()) + (double) (p.getZ() - from.getZ()) * (double) (p.getZ() - from.getZ());
                if (d < bestD) { bestD = d; best = p; }
            }
        }
        return best;
    }
}
