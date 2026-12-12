package com.burgerlord;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class CloneSpawnEgg extends Item {
    public CloneSpawnEgg(Item.Properties properties) {
        super(properties);
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel level2 = (ServerLevel) level;
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        Entity spawned = ((EntityType) ModEntities.ARTEM_CLONE.get()).spawn(level2, context.getItemInHand(), (LivingEntity) context.getPlayer(), pos, EntitySpawnReason.SPAWN_ITEM_USE, true, false);
        if (spawned != null) {
            if (context.getPlayer() == null || !context.getPlayer().hasInfiniteMaterials()) {
                context.getItemInHand().shrink(1);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
