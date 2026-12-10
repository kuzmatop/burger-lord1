package com.burgerlord;

import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Главный класс мода "Повелитель бургеров". */
@Mod(BurgerLordMod.MODID)
public class BurgerLordMod {
    public static final String MODID = "burgerlord";

    public BurgerLordMod(FMLJavaModLoadingContext context) {
        BusGroup modBus = context.getModBusGroup();
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
    }
}
