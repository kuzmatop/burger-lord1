package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

/** Где в мире стоят королевства Артемки: детерминированно по сиду (ячейки KINGDOM_CELL). */
public final class KingdomLocator {
    private KingdomLocator() {}

    /** Центр королевства в ячейке (cx, cz) или null, если в этой ячейке его нет. */
    public static BlockPos inCell(ServerLevel level, int cx, int cz) {
        int cell = BossConstants.KINGDOM_CELL;
        RandomSource r = RandomSource.create(level.getSeed() * 31L + cx * 341873128712L + cz * 132897987541L + 77L);
        if (r.nextInt(100) >= BossConstants.KINGDOM_CHANCE_PERCENT) return null;
        int x = cx * cell + 90 + r.nextInt(cell - 180);
        int z = cz * cell + 90 + r.nextInt(cell - 180);
        return new BlockPos(x, 0, z);
    }

    /** Ближайшее королевство (по горизонтали) в пределах cellRadius ячеек. */
    public static BlockPos nearest(ServerLevel level, BlockPos from, int cellRadius) {
        int cell = BossConstants.KINGDOM_CELL;
        int pcx = Math.floorDiv(from.getX(), cell);
        int pcz = Math.floorDiv(from.getZ(), cell);
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -cellRadius; dx <= cellRadius; dx++) {
            for (int dz = -cellRadius; dz <= cellRadius; dz++) {
                BlockPos p = inCell(level, pcx + dx, pcz + dz);
                if (p == null) continue;
                double d = (double) (p.getX() - from.getX()) * (p.getX() - from.getX())
                        + (double) (p.getZ() - from.getZ()) * (p.getZ() - from.getZ());
                if (d < bestD) {
                    bestD = d;
                    best = p;
                }
            }
        }
        return best;
    }
}
