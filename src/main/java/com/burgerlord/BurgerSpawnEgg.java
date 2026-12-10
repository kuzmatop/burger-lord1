package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Собственное яйцо призыва (энтити достаётся лениво при использовании,
 * поэтому нет проблем с порядком регистрации).
 */
public class BurgerSpawnEgg extends Item {
    public BurgerSpawnEgg(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        Entity spawned = ModEntities.BURGER_LORD.get().spawn(level, context.getItemInHand(),
                context.getPlayer(), pos, EntitySpawnReason.SPAWN_ITEM_USE, true, false);
        if (spawned != null) {
            if (context.getPlayer() == null || !context.getPlayer().hasInfiniteMaterials()) {
                context.getItemInHand().shrink(1);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
