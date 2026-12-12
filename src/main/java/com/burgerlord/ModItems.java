/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.Identifier
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.food.FoodProperties$Builder
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.Rarity
 *  net.minecraft.world.item.component.ItemLore
 *  net.minecraft.world.item.equipment.ArmorType
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package com.burgerlord;

import com.burgerlord.BurgerItem;
import com.burgerlord.BurgerMaterials;
import com.burgerlord.BurgerPhoneItem;
import com.burgerlord.BurgerSpawnEgg;
import com.burgerlord.McFoodItem;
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
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"burgerlord");
    public static final RegistryObject<Item> BURGER = ITEMS.register("burger", () -> new BurgerItem(ModItems.props("burger").rarity(Rarity.EPIC).food(new FoodProperties.Builder().nutrition(20).saturationModifier(1.0f).alwaysEdible().build()).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, (Object)true).component(DataComponents.LORE, (Object)new ItemLore(List.of(Component.translatable((String)"item.burgerlord.burger.lore1").withStyle(ChatFormatting.GOLD), Component.translatable((String)"item.burgerlord.burger.lore2").withStyle(ChatFormatting.RED), Component.translatable((String)"item.burgerlord.burger.lore3").withStyle(ChatFormatting.DARK_RED))))));
    public static final RegistryObject<Item> SPAWN_EGG = ITEMS.register("burger_lord_spawn_egg", () -> new BurgerSpawnEgg(ModItems.props("burger_lord_spawn_egg")));
    public static final RegistryObject<Item> BURGER_PHONE = ITEMS.register("burger_phone", () -> new BurgerPhoneItem(ModItems.props("burger_phone").stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> FRIES = ModItems.food("fries", 4, 0.6f, 180, "\u041a\u0430\u0440\u0442\u043e\u0448\u043a\u0430 \u0444\u0440\u0438! \u0425\u0440\u0443\u0441\u0442\u0438\u0442 \u043a\u0430\u043a \u043c\u043e\u0438 \u0432\u0440\u0430\u0433\u0438. \u041b\u0430\u0434\u043d\u043e, \u043c\u0438\u0440, \u043f\u043e\u043a\u0430 \u044f \u0436\u0443\u044e.");
    public static final RegistryObject<Item> NUGGETS = ModItems.food("nuggets", 6, 0.8f, 300, "\u041d\u0430\u0433\u0435\u0442\u0441\u044b! \u0422\u044b \u0437\u043d\u0430\u0435\u0448\u044c \u043f\u0443\u0442\u044c \u043a \u0441\u0435\u0440\u0434\u0446\u0443 \u043a\u043e\u0440\u043e\u043b\u044f. \u041f\u0435\u0440\u0435\u043c\u0438\u0440\u0438\u0435!");
    public static final RegistryObject<Item> CHEESEBURGER = ModItems.food("cheeseburger", 8, 0.9f, 300, "\u0427\u0438\u0437\u0431\u0443\u0440\u0433\u0435\u0440, \u0434\u0430 \u0435\u0449\u0451 \u0438 \u0433\u043e\u0440\u044f\u0447\u0438\u0439? \u041e\u0442\u043b\u0438\u0447\u043d\u043e. \u041d\u0435 \u0442\u0440\u043e\u0433\u0430\u044e \u0442\u0435\u0431\u044f, \u043f\u043e\u043a\u0430 \u0435\u043c.");
    public static final RegistryObject<Item> COLA = ModItems.food("cola", 2, 0.3f, 120, "\u041a\u043e\u043b\u0430 \u0441 \u043f\u0443\u0437\u044b\u0440\u044c\u043a\u0430\u043c\u0438! \u041f\u043e\u0434\u043a\u0443\u043f\u0438\u043b, \u0433\u0435\u0440\u043e\u0439. \u041f\u0435\u0439 \u0441\u043f\u043e\u043a\u043e\u0439\u043d\u043e.");
    public static final RegistryObject<Item> ICE_CREAM = ModItems.food("ice_cream", 3, 0.5f, 240, "\u041c\u043e\u0440\u043e\u0436\u0435\u043d\u043e\u0435! \u041e\u0445\u043b\u0430\u0436\u0434\u0430\u0435\u0442 \u043c\u043e\u0439 \u043a\u0435\u0442\u0447\u0443\u043f\u043d\u044b\u0439 \u0433\u043d\u0435\u0432. \u041c\u0438\u0440!");
    public static final RegistryObject<Item> HAPPY_SET = ModItems.food("happy_set", 12, 1.0f, 600, "\u0425\u042d\u041f\u041f\u0418-\u0421\u0415\u0422?! \u0421 \u0438\u0433\u0440\u0443\u0448\u043a\u043e\u0439?! \u0422\u044b \u043c\u043e\u0439 \u043b\u0443\u0447\u0448\u0438\u0439 \u0434\u0440\u0443\u0433, \u0433\u0435\u0440\u043e\u0439! \u041c\u0438\u0440 \u043d\u0430 \u0446\u0435\u043b\u044b\u0445 \u0434\u0435\u0441\u044f\u0442\u044c \u043c\u0438\u043d\u0443\u0442!");
    public static final RegistryObject<Item> BURGER_SWORD = ITEMS.register("burger_sword", () -> new Item(ModItems.props("burger_sword").rarity(Rarity.EPIC).sword(BurgerMaterials.SWORD, 3.0f, -2.4f)));
    public static final RegistryObject<Item> BURGER_PICKAXE = ITEMS.register("burger_pickaxe", () -> new Item(ModItems.props("burger_pickaxe").rarity(Rarity.EPIC).pickaxe(BurgerMaterials.PICKAXE, 1.0f, -2.8f)));
    public static final RegistryObject<Item> BURGER_HELMET = ITEMS.register("burger_helmet", () -> new Item(ModItems.props("burger_helmet").rarity(Rarity.EPIC).humanoidArmor(BurgerMaterials.ARMOR, ArmorType.HELMET)));
    public static final RegistryObject<Item> BURGER_CHESTPLATE = ITEMS.register("burger_chestplate", () -> new Item(ModItems.props("burger_chestplate").rarity(Rarity.EPIC).humanoidArmor(BurgerMaterials.ARMOR, ArmorType.CHESTPLATE)));
    public static final RegistryObject<Item> BURGER_LEGGINGS = ITEMS.register("burger_leggings", () -> new Item(ModItems.props("burger_leggings").rarity(Rarity.EPIC).humanoidArmor(BurgerMaterials.ARMOR, ArmorType.LEGGINGS)));
    public static final RegistryObject<Item> BURGER_BOOTS = ITEMS.register("burger_boots", () -> new Item(ModItems.props("burger_boots").rarity(Rarity.EPIC).humanoidArmor(BurgerMaterials.ARMOR, ArmorType.BOOTS)));

    public static final RegistryObject<Item> COIN = ITEMS.register("burger_coin", () -> new Item(ModItems.props("burger_coin")));
    public static final RegistryObject<Item> CREAM_PIE = ModItems.food("cream_pie", 5, 0.6f, 240, "Кремовый пирог! Ты знаешь, как задобрить короля. Мир!");
    public static final RegistryObject<Item> HEADACHE_PILL = ITEMS.register("headache_pill", () -> new PillItem(ModItems.props("headache_pill")));
    public static final RegistryObject<Item> ENERGY_DRINK = ITEMS.register("energy_drink", () -> new EnergyDrinkItem(ModItems.props("energy_drink").food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).alwaysEdible().build())));
    public static final RegistryObject<Item> FAMILY_BUCKET = ITEMS.register("family_bucket", () -> new FamilyBucketItem(ModItems.props("family_bucket").rarity(Rarity.RARE).food(new FoodProperties.Builder().nutrition(14).saturationModifier(1.0f).alwaysEdible().build())));
    public static final RegistryObject<Item> CLONE_SPAWN_EGG = ITEMS.register("artem_clone_spawn_egg", () -> new CloneSpawnEgg(ModItems.props("artem_clone_spawn_egg")));
    public static final RegistryObject<Item> APP_FOOD = ITEMS.register("app_food", () -> new Item(ModItems.props("app_food")));
    public static final RegistryObject<Item> APP_TAXI = ITEMS.register("app_taxi", () -> new Item(ModItems.props("app_taxi")));
    public static final RegistryObject<Item> APP_MAP = ITEMS.register("app_map", () -> new Item(ModItems.props("app_map")));
    public static final RegistryObject<Item> APP_CALL = ITEMS.register("app_call", () -> new Item(ModItems.props("app_call")));
    public static final RegistryObject<Item> APP_BANK = ITEMS.register("app_bank", () -> new Item(ModItems.props("app_bank")));
    public static final RegistryObject<Item> APP_RADIO = ITEMS.register("app_radio", () -> new Item(ModItems.props("app_radio")));
    public static final RegistryObject<Item> APP_FLASH = ITEMS.register("app_flash", () -> new Item(ModItems.props("app_flash")));
    public static final RegistryObject<Item> APP_WANTED = ITEMS.register("app_wanted", () -> new Item(ModItems.props("app_wanted")));
    public static final RegistryObject<Item> APP_BACK = ITEMS.register("app_back", () -> new Item(ModItems.props("app_back")));
    public static final RegistryObject<Item> APP_PLUS = ITEMS.register("app_plus", () -> new Item(ModItems.props("app_plus")));
    public static final RegistryObject<Item> APP_HOME = ITEMS.register("app_home", () -> new Item(ModItems.props("app_home")));
    public static final RegistryObject<Item> APP_BUY = ITEMS.register("app_buy", () -> new Item(ModItems.props("app_buy")));
    public static final RegistryObject<Item> APP_SWAP = ITEMS.register("app_swap", () -> new Item(ModItems.props("app_swap")));
    public static final RegistryObject<Item> APP_SOS = ITEMS.register("app_sos", () -> new Item(ModItems.props("app_sos")));

    static Item.Properties props(String name) {
        return new Item.Properties().setId(ResourceKey.create((ResourceKey)Registries.ITEM, (Identifier)Identifier.fromNamespaceAndPath((String)"burgerlord", (String)name)));
    }

    private static RegistryObject<Item> food(String name, int nutrition, float sat, int peaceSeconds, String thanks) {
        return ITEMS.register(name, () -> new McFoodItem(ModItems.props(name).food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(sat).alwaysEdible().build()), peaceSeconds, thanks));
    }
}

