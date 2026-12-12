package com.burgerlord;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Семейное ведро: ест один, а лечатся все рядом (кооп!). */
public class FamilyBucketItem extends Item {
    public FamilyBucketItem(Item.Properties properties) {
        super(properties);
    }

    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            for (Player p : level.getEntitiesOfClass(Player.class, entity.getBoundingBox().inflate(12.0), e -> e.isAlive())) {
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1));
                p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 1200, 0));
                p.addEffect(new MobEffectInstance(MobEffects.SATURATION, 100, 0));
                if (p != entity) p.displayClientMessage(Component.literal("Вас угостили семейным ведром!"), true);
            }
            level.playSound(null, entity.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.2f, 0.6f);
        }
        return result;
    }
}
