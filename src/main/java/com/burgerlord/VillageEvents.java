package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Когда игрок заходит в деревню (Верхний мир), рядом строится дом Повелителя
 * и в нём появляется сам босс. Босс видим клиенту (а значит и боссбар) в радиусе трекинга.
 */
@Mod.EventBusSubscriber(modid = BurgerLordMod.MODID, bus = Mod.EventBusSubscriber.Bus.BOTH)
public class VillageEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player)) return;
        if (player.tickCount % 40 != 0) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;

        BlockPos pos = player.blockPosition();
        if (!level.isVillage(pos)) return;

        int size = BossConstants.VILLAGE_CELL_SIZE;
        String tag = "burgerlord_cell_" + Math.floorDiv(pos.getX(), size) + "_" + Math.floorDiv(pos.getZ(), size);
        if (player.getTags().contains(tag)) return;

        // Босс уже есть неподалёку (его вызвал другой игрок) — второго не делаем
        AABB box = new AABB(pos).inflate(size, 64, size);
        if (!level.getEntitiesOfClass(BurgerLordEntity.class, box).isEmpty()) {
            player.addTag(tag);
            return;
        }

        BlockPos spawnPos = BurgerHouse.tryBuild(level, pos);
        if (spawnPos == null) return; // не нашли ровное место — попробуем позже

        BurgerLordEntity boss = ModEntities.BURGER_LORD.get().create(level, EntitySpawnReason.EVENT);
        if (boss == null) return;
        boss.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0.0f, 0.0f);
        level.addFreshEntity(boss);
        BurgerMinionEntity.spawnAround(level, spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 3, null, BossConstants.MINION_CAP_NORMAL);
        player.addTag(tag);

        player.displayClientMessage(Component.translatable("message.burgerlord.village_enter"), true);
        level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.0f, 0.5f);
    }
}
