package com.burgerlord;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BurgerLordMod.MODID, bus = Mod.EventBusSubscriber.Bus.BOTH)
public class CreativeTabEvents {
    @SubscribeEvent
    public static void onCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.BURGER.get());
            event.accept(ModItems.FRIES.get());
            event.accept(ModItems.NUGGETS.get());
            event.accept(ModItems.CHEESEBURGER.get());
            event.accept(ModItems.COLA.get());
            event.accept(ModItems.ICE_CREAM.get());
            event.accept(ModItems.HAPPY_SET.get());
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.BURGER_PHONE.get());
            event.accept(ModItems.BURGER_PICKAXE.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.BURGER_SWORD.get());
            event.accept(ModItems.BURGER_HELMET.get());
            event.accept(ModItems.BURGER_CHESTPLATE.get());
            event.accept(ModItems.BURGER_LEGGINGS.get());
            event.accept(ModItems.BURGER_BOOTS.get());
        }
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.SPAWN_EGG.get());
        }
    }
}
