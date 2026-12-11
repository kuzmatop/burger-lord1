package com.burgerlord;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemLore;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BurgerLordMod.MODID);

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, name)));
    }

    public static final RegistryObject<Item> BURGER = ITEMS.register("burger",
            () -> new BurgerItem(props("burger")
                    .rarity(Rarity.EPIC)
                    .food(new FoodProperties.Builder().nutrition(20).saturationModifier(1.0f).alwaysEdible().build())
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .component(DataComponents.LORE, new ItemLore(List.of(
                            Component.translatable("item.burgerlord.burger.lore1").withStyle(ChatFormatting.GOLD),
                            Component.translatable("item.burgerlord.burger.lore2").withStyle(ChatFormatting.RED),
                            Component.translatable("item.burgerlord.burger.lore3").withStyle(ChatFormatting.DARK_RED))))));

    public static final RegistryObject<Item> SPAWN_EGG = ITEMS.register("burger_lord_spawn_egg",
            () -> new BurgerSpawnEgg(props("burger_lord_spawn_egg")));

    public static final RegistryObject<Item> BURGER_PHONE = ITEMS.register("burger_phone",
            () -> new BurgerPhoneItem(props("burger_phone").stacksTo(1).rarity(Rarity.UNCOMMON)));
}
