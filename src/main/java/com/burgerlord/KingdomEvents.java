package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Королевства Артемки в обычном мире: когда игрок подходит ближе 130 блоков к месту королевства
 * (оно определяется по сиду, см. KingdomLocator) и чанки загружены — замок строится, а Артемка
 * получает 5 стадий. Повторно замок не строится (маркер в основании).
 */
@Mod.EventBusSubscriber(modid = BurgerLordMod.MODID, bus = Mod.EventBusSubscriber.Bus.BOTH)
public class KingdomEvents {
    private static final int RANGE = 130;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player)) return;
        if (player.tickCount % 60 != 7) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;

        int cell = BossConstants.KINGDOM_CELL;
        int pcx = Math.floorDiv(player.getBlockX(), cell);
        int pcz = Math.floorDiv(player.getBlockZ(), cell);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos k = KingdomLocator.inCell(level, pcx + dx, pcz + dz);
                if (k == null) continue;
                double ddx = k.getX() - player.getX();
                double ddz = k.getZ() - player.getZ();
                if (ddx * ddx + ddz * ddz > (double) RANGE * RANGE) continue;
                if (!BurgerCastle.chunksLoaded(level, k.getX(), k.getZ())) continue;
                if (BurgerCastle.hasMarker(level, k.getX(), k.getZ())) continue;
                spawnKingdom(level, k.getX(), k.getZ());
                return; // не более одного за раз, чтобы не было лага
            }
        }
    }

    private static void spawnKingdom(ServerLevel level, int cx, int cz) {
        BlockPos throne = BurgerCastle.build(level, cx, cz);

        BurgerLordEntity boss = ModEntities.BURGER_LORD.get().create(level, EntitySpawnReason.EVENT);
        if (boss != null) {
            boss.makeKingdomLord();
            boss.snapTo(throne.getX() + 0.5, throne.getY(), throne.getZ() + 0.5, 0.0f, 0.0f);
            level.addFreshEntity(boss);
        }
        // гарнизон: котлетки в дворе
        BurgerMinionEntity.spawnAround(level, cx + 0.5, throne.getY(), cz + 12.5, 5, null, BossConstants.MINION_CAP_NORMAL);
        BurgerMinionEntity.spawnAround(level, cx - 12.5, throne.getY(), cz + 3.5, 3, null, BossConstants.MINION_CAP_NORMAL);
    }
}
