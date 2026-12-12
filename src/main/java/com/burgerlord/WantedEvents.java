package com.burgerlord;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Розыск: бьёшь жителей города -> приезжает полиция (котлетки в форме). */
@Mod.EventBusSubscriber(modid = "burgerlord", bus = Mod.EventBusSubscriber.Bus.BOTH)
public class WantedEvents {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        Player player = event.player();
        if (!(player instanceof ServerPlayer)) return;
        ServerPlayer sp = (ServerPlayer) player;
        if (sp.tickCount == 5) { WantedSystem.clear(sp); return; }
        if (sp.tickCount % 10 != 3) return;
        ServerLevel level = sp.level();
        if (!(level instanceof ServerLevel)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        long now = level.getGameTime();

        BlockPos city = CityLocator.nearest(level, sp.blockPosition(), 1);
        boolean nearCity = city != null && horizontalDistSq(city, sp) < 130.0 * 130.0;

        if (nearCity) {
            List<LivingEntity> citizens = level.getEntitiesOfClass(LivingEntity.class, sp.getBoundingBox().inflate(20.0),
                    e -> e.getType() == EntityType.VILLAGER);
            for (LivingEntity v : citizens) {
                if (v.getLastHurtByMob() == sp && v.tickCount - v.getLastHurtByMobTimestamp() < 14
                        && now - WantedSystem.lastCrime(sp) > 30) {
                    WantedSystem.crime(sp, v.isDeadOrDying() ? 2 : 1, now);
                    sp.displayClientMessage(Component.literal("Вы совершили преступление! Розыск: "
                            + WantedSystem.starsText(WantedSystem.get(sp))), false);
                    break;
                }
            }
        }

        int stars = WantedSystem.get(sp);
        if (stars <= 0) return;
        // Снижение розыска, если давно не было преступлений
        if (now - WantedSystem.lastCrime(sp) > 1200 && sp.tickCount % 400 < 10) {
            WantedSystem.set(sp, stars - 1);
            stars = WantedSystem.get(sp);
            if (stars == 0) {
                sp.displayClientMessage(Component.literal("Розыск снят. Полиция потеряла вас из виду."), true);
                return;
            }
        }
        if (sp.tickCount % 20 < 10) {
            sp.displayClientMessage(Component.literal("РОЗЫСК " + WantedSystem.starsText(stars)), true);
        }
        if (sp.tickCount % 100 < 10) {
            BurgerMinionEntity.spawnAround(level, sp.getX(), sp.getY(), sp.getZ(), stars, sp, 3 + stars * 3);
        }
    }

    private static double horizontalDistSq(BlockPos p, Player pl) {
        double dx = p.getX() - pl.getX();
        double dz = p.getZ() - pl.getZ();
        return dx * dx + dz * dz;
    }
}
