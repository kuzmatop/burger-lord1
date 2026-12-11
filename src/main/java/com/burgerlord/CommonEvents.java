package com.burgerlord;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BurgerLordMod.MODID, bus = Mod.EventBusSubscriber.Bus.BOTH)
public class CommonEvents {
    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.BURGER_LORD.get(), BurgerLordEntity.createAttributes().build());
        event.put(ModEntities.BURGER_MINION.get(), BurgerMinionEntity.createAttributes().build());
        event.put(ModEntities.COURIER.get(), CourierEntity.createAttributes().build());
        event.put(ModEntities.TAXI.get(), TaxiEntity.createAttributes().build());
    }
}
