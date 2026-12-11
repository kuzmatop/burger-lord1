package com.burgerlord;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Фастфуд из меню Артемки. Можно съесть сам. А можно: держать в руке (Артемка и котлетки идут на запах)
 * или дать ему (ПКМ по Артемке/котлетке) — тогда наступает перемирие.
 */
public class McFoodItem extends Item {
    private final int peaceSeconds;
    private final String thanks;

    public McFoodItem(Properties properties, int peaceSeconds, String thanks) {
        super(properties);
        this.peaceSeconds = peaceSeconds;
        this.thanks = thanks;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        boolean isBoss = target instanceof BurgerLordEntity;
        if (!isBoss && !(target instanceof BurgerMinionEntity)) {
            return InteractionResult.PASS;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }
        BurgerPeace.appease(player, level.getGameTime() + peaceSeconds * 20L);

        // все из свиты, кто целился в этого игрока, успокаиваются
        for (Mob m : level.getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(48.0),
                e -> e instanceof BurgerLordEntity || e instanceof BurgerMinionEntity)) {
            if (m.getTarget() == player) m.setTarget(null);
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY() + 1.5, target.getZ(), 15, 0.6, 0.8, 0.6, 0.02);

        if (target instanceof BurgerLordEntity boss) {
            boss.say(level, thanks);
        }
        player.displayClientMessage(Component.literal("Перемирие на " + peaceSeconds + " сек."), true);
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
