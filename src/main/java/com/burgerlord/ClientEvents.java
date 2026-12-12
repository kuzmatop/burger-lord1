/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.EntityType
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterLayerDefinitions
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.eventbus.api.listener.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.burgerlord;

import com.burgerlord.BurgerLordRenderer;
import com.burgerlord.BurgerMinionRenderer;
import com.burgerlord.CourierRenderer;
import com.burgerlord.ModEntities;
import com.burgerlord.ModLayers;
import com.burgerlord.TaxiRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="burgerlord", bus=Mod.EventBusSubscriber.Bus.BOTH, value={Dist.CLIENT})
public class ClientEvents {
    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModLayers.BURGER_LORD, ModLayers::burgerLord);
        event.registerLayerDefinition(ModLayers.TAXI, ModLayers::taxi);
        event.registerLayerDefinition(ModLayers.ARTEM_CLONE, ModLayers::artemClone);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((EntityType)ModEntities.BURGER_LORD.get(), BurgerLordRenderer::new);
        event.registerEntityRenderer((EntityType)ModEntities.BURGER_MINION.get(), BurgerMinionRenderer::new);
        event.registerEntityRenderer((EntityType)ModEntities.COURIER.get(), CourierRenderer::new);
        event.registerEntityRenderer((EntityType)ModEntities.TAXI.get(), TaxiRenderer::new);
        event.registerEntityRenderer((EntityType)ModEntities.ARTEM_CLONE.get(), ArtemCloneRenderer::new);
    }

    @SubscribeEvent
    public static void onClientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.PHONE.get(), PhoneScreen::new));
    }
}

