package com.burgerlord;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Бургер Повелителя. После съедения: 1000 HP (Health Boost) и Сила II.
 * Эффекты бесконечные: пропадают при смерти или если выпить молоко.
 */
public class BurgerItem extends Item {
    public BurgerItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            entity.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, MobEffectInstance.INFINITE_DURATION,
                    BossConstants.BURGER_HEALTH_BOOST_AMPLIFIER));
            entity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, MobEffectInstance.INFINITE_DURATION,
                    BossConstants.BURGER_STRENGTH_AMPLIFIER));
            // Максимум здоровья вырос — долечиваем до полного
            entity.setHealth(entity.getMaxHealth());
            level.playSound(null, entity.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1.0f, 0.7f);
        }
        return result;
    }
}
