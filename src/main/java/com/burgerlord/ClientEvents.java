package com.burgerlord;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BurgerLordMod.MODID, bus = Mod.EventBusSubscriber.Bus.BOTH, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModLayers.BURGER_LORD, ModLayers::burgerLord);
        event.registerLayerDefinition(ModLayers.TAXI, ModLayers::taxi);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BURGER_LORD.get(), BurgerLordRenderer::new);
        event.registerEntityRenderer(ModEntities.BURGER_MINION.get(), BurgerMinionRenderer::new);
        event.registerEntityRenderer(ModEntities.COURIER.get(), CourierRenderer::new);
        event.registerEntityRenderer(ModEntities.TAXI.get(), TaxiRenderer::new);
    }
}
