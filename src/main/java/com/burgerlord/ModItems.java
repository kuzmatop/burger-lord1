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
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BurgerLordMod.MODID);

    static Item.Properties props(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, name)));
    }

    // ---------------- легендарный бургер ----------------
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

    // ---------------- меню Артемки (еда-приманка) ----------------
    private static RegistryObject<Item> food(String name, int nutrition, float sat, int peaceSeconds, String thanks) {
        return ITEMS.register(name, () -> new McFoodItem(props(name)
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(sat).alwaysEdible().build()),
                peaceSeconds, thanks));
    }

    public static final RegistryObject<Item> FRIES = food("fries", 4, 0.6f, 180,
            "Картошка фри! Хрустит как мои враги. Ладно, мир, пока я жую.");
    public static final RegistryObject<Item> NUGGETS = food("nuggets", 6, 0.8f, 300,
            "Нагетсы! Ты знаешь путь к сердцу короля. Перемирие!");
    public static final RegistryObject<Item> CHEESEBURGER = food("cheeseburger", 8, 0.9f, 300,
            "Чизбургер, да ещё и горячий? Отлично. Не трогаю тебя, пока ем.");
    public static final RegistryObject<Item> COLA = food("cola", 2, 0.3f, 120,
            "Кола с пузырьками! Подкупил, герой. Пей спокойно.");
    public static final RegistryObject<Item> ICE_CREAM = food("ice_cream", 3, 0.5f, 240,
            "Мороженое! Охлаждает мой кетчупный гнев. Мир!");
    public static final RegistryObject<Item> HAPPY_SET = food("happy_set", 12, 1.0f, 600,
            "ХЭППИ-СЕТ?! С игрушкой?! Ты мой лучший друг, герой! Мир на целых десять минут!");

    // ---------------- бургерные инструменты ----------------
    public static final RegistryObject<Item> BURGER_SWORD = ITEMS.register("burger_sword",
            () -> new Item(props("burger_sword").rarity(Rarity.EPIC).sword(BurgerMaterials.SWORD, 3.0f, -2.4f)));
    public static final RegistryObject<Item> BURGER_PICKAXE = ITEMS.register("burger_pickaxe",
            () -> new Item(props("burger_pickaxe").rarity(Rarity.EPIC).pickaxe(BurgerMaterials.PICKAXE, 1.0f, -2.8f)));

    // ---------------- бургерная броня ----------------
    public static final RegistryObject<Item> BURGER_HELMET = ITEMS.register("burger_helmet",
            () -> new Item(props("burger_helmet").rarity(Rarity.EPIC).humanoidArmor(BurgerMaterials.ARMOR, ArmorType.HELMET)));
    public static final RegistryObject<Item> BURGER_CHESTPLATE = ITEMS.register("burger_chestplate",
            () -> new Item(props("burger_chestplate").rarity(Rarity.EPIC).humanoidArmor(BurgerMaterials.ARMOR, ArmorType.CHESTPLATE)));
    public static final RegistryObject<Item> BURGER_LEGGINGS = ITEMS.register("burger_leggings",
            () -> new Item(props("burger_leggings").rarity(Rarity.EPIC).humanoidArmor(BurgerMaterials.ARMOR, ArmorType.LEGGINGS)));
    public static final RegistryObject<Item> BURGER_BOOTS = ITEMS.register("burger_boots",
            () -> new Item(props("burger_boots").rarity(Rarity.EPIC).humanoidArmor(BurgerMaterials.ARMOR, ArmorType.BOOTS)));
}
