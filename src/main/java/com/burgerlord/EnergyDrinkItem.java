package com.burgerlord;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Энергетик «Бургер-Булл». */
public class EnergyDrinkItem extends Item {
    public EnergyDrinkItem(Item.Properties properties) {
        super(properties);
    }

    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 2));
            entity.addEffect(new MobEffectInstance(MobEffects.HASTE, 1200, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 1200, 1));
            level.playSound(null, entity.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.0f, 1.4f);
        }
        return result;
    }
}
