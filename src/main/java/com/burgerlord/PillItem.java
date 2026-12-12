package com.burgerlord;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;

/** Таблетка от головы: ПКМ по клону Артёма делает его союзником, ПКМ в воздух лечит тошноту. */
public class PillItem extends Item {
    public PillItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel) {
            player.removeEffect(MobEffects.NAUSEA);
            player.removeEffect(MobEffects.BLINDNESS);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
            player.displayClientMessage(Component.literal("Голова больше не болит. Почти."), true);
            ItemStack s = player.getItemInHand(hand);
            if (!player.hasInfiniteMaterials()) s.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
