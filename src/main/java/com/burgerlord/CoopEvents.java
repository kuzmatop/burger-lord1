package com.burgerlord;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Командные бонусы: чем больше друзей рядом, тем сильнее «Бургерная семья». */
@Mod.EventBusSubscriber(modid = "burgerlord", bus = Mod.EventBusSubscriber.Bus.BOTH)
public class CoopEvents {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        Player player = event.player();
        if (!(player instanceof ServerPlayer)) return;
        ServerPlayer sp = (ServerPlayer) player;
        if (sp.tickCount % 100 != 50) return;
        ServerLevel level = sp.level();
        if (!(level instanceof ServerLevel)) return;
        int mates = level.getEntitiesOfClass(Player.class, sp.getBoundingBox().inflate(16.0),
                e -> e != sp && e.isAlive() && !e.isSpectator()).size();
        if (mates <= 0) return;
        sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0, true, true));
        if (mates >= 2) {
            sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 0, true, true));
            sp.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 0, true, true));
            sp.displayClientMessage(Component.literal("Бургерная семья " + (mates + 1) + "/3: регенерация и защита"), true);
        } else {
            sp.displayClientMessage(Component.literal("Дуэт: вместе веселее (скорость)"), true);
        }
    }
}
