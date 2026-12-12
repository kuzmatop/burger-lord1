package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Строит Бургер-Сити вокруг игроков (вместо деревень) и двигает очередь строительства. */
@Mod.EventBusSubscriber(modid = "burgerlord", bus = Mod.EventBusSubscriber.Bus.BOTH)
public class CityEvents {
    private static final int TRIGGER = 95;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        Player player = event.player();
        if (!(player instanceof ServerPlayer)) return;
        ServerPlayer sp = (ServerPlayer) player;
        ServerLevel level = sp.level();
        if (!(level instanceof ServerLevel)) return;
        BurgerCity.runQueueStep();
        if (sp.tickCount % 60 != 11) return;
        if (level.dimension() != Level.OVERWORLD) return;
        int cell = CityLocator.CELL;
        int pcx = Math.floorDiv(sp.getBlockX(), cell);
        int pcz = Math.floorDiv(sp.getBlockZ(), cell);
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                BlockPos k = CityLocator.inCell(level, pcx + dx, pcz + dz);
                if (k == null) continue;
                double ddx = (double) k.getX() - sp.getX();
                double ddz = (double) k.getZ() - sp.getZ();
                if (ddx * ddx + ddz * ddz > (double) (TRIGGER * TRIGGER)) continue;
                if (BurgerCity.isKnown(level, k.getX(), k.getZ())) continue;
                if (!BurgerCity.chunksLoaded(level, k.getX(), k.getZ())) continue;
                if (BurgerCity.start(level, k.getX(), k.getZ())) {
                    sp.displayClientMessage(Component.translatable("message.burgerlord.city_rises"), true);
                    return;
                }
            }
        }
    }
}
