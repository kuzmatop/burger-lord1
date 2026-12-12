/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.item.CreativeModeTabs
 *  net.minecraft.world.level.ItemLike
 *  net.minecraftforge.event.BuildCreativeModeTabContentsEvent
 *  net.minecraftforge.eventbus.api.listener.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.burgerlord;

import com.burgerlord.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="burgerlord", bus=Mod.EventBusSubscriber.Bus.BOTH)
public class CreativeTabEvents {
    @SubscribeEvent
    public static void onCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept((ItemLike)ModItems.BURGER.get());
            event.accept((ItemLike)ModItems.FRIES.get());
            event.accept((ItemLike)ModItems.NUGGETS.get());
            event.accept((ItemLike)ModItems.CHEESEBURGER.get());
            event.accept((ItemLike)ModItems.COLA.get());
            event.accept((ItemLike)ModItems.ICE_CREAM.get());
            event.accept((ItemLike)ModItems.HAPPY_SET.get());
            event.accept((ItemLike)ModItems.CREAM_PIE.get());
            event.accept((ItemLike)ModItems.FAMILY_BUCKET.get());
            event.accept((ItemLike)ModItems.ENERGY_DRINK.get());
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept((ItemLike)ModItems.BURGER_PHONE.get());
            event.accept((ItemLike)ModItems.BURGER_PICKAXE.get());
            event.accept((ItemLike)ModItems.COIN.get());
            event.accept((ItemLike)ModItems.HEADACHE_PILL.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept((ItemLike)ModItems.BURGER_SWORD.get());
            event.accept((ItemLike)ModItems.BURGER_HELMET.get());
            event.accept((ItemLike)ModItems.BURGER_CHESTPLATE.get());
            event.accept((ItemLike)ModItems.BURGER_LEGGINGS.get());
            event.accept((ItemLike)ModItems.BURGER_BOOTS.get());
        }
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept((ItemLike)ModItems.SPAWN_EGG.get());
            event.accept((ItemLike)ModItems.CLONE_SPAWN_EGG.get());
        }
    }
}

