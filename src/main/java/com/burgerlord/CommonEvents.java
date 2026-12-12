/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.EntityType
 *  net.minecraftforge.event.entity.EntityAttributeCreationEvent
 *  net.minecraftforge.eventbus.api.listener.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.burgerlord;

import com.burgerlord.BurgerLordEntity;
import com.burgerlord.BurgerMinionEntity;
import com.burgerlord.CourierEntity;
import com.burgerlord.ModEntities;
import com.burgerlord.TaxiEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="burgerlord", bus=Mod.EventBusSubscriber.Bus.BOTH)
public class CommonEvents {
    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put((EntityType)ModEntities.BURGER_LORD.get(), BurgerLordEntity.createAttributes().build());
        event.put((EntityType)ModEntities.BURGER_MINION.get(), BurgerMinionEntity.createAttributes().build());
        event.put((EntityType)ModEntities.COURIER.get(), CourierEntity.createAttributes().build());
        event.put((EntityType)ModEntities.TAXI.get(), TaxiEntity.createAttributes().build());
        event.put((EntityType)ModEntities.ARTEM_CLONE.get(), ArtemCloneEntity.createAttributes().build());
    }
}

