package com.burgerlord;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.MENU_TYPES, (String)"burgerlord");
    public static final RegistryObject<MenuType<PhoneMenu>> PHONE = MENUS.register("phone", () -> IForgeMenuType.create((id, inv, data) -> new PhoneMenu(id, inv)));
}
