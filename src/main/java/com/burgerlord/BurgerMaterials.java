package com.burgerlord;

import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Бургерные материалы (крафтятся из бургеров с Артемки).
 * Броня: вдвое прочнее незеритовой. Меч: вдвое сильнее. Кирка: вдвое быстрее копает.
 */
public final class BurgerMaterials {
    private BurgerMaterials() {}

    /** Чем чинится: только бургер Артемки (см. data/burgerlord/tags/item/burger_repair.json). */
    public static final TagKey<Item> REPAIR = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "burger_repair"));

    // Незерит: прочность 2031, скорость 9, бонус урона 4.
    /** Меч: бонус урона 12 вместо 4 (3 + 12 + 1 = 16 урона против 8 у незеритового меча). */
    public static final ToolMaterial SWORD = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            4062, 9.0f, 12.0f, 30, REPAIR);
    /** Кирка: скорость 18 вместо 9, урон как у незеритовой. */
    public static final ToolMaterial PICKAXE = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            4062, 18.0f, 4.0f, 30, REPAIR);

    public static final ResourceKey<EquipmentAsset> ARMOR_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID,
            Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "burger"));

    // Незерит: 3/6/8/3 защиты, 37 прочности на множитель, 3 стойкости. Тут всё вдвое.
    public static final ArmorMaterial ARMOR = new ArmorMaterial(74,
            Map.of(ArmorType.BOOTS, 6, ArmorType.LEGGINGS, 12, ArmorType.CHESTPLATE, 16,
                    ArmorType.HELMET, 6, ArmorType.BODY, 22),
            30, SoundEvents.ARMOR_EQUIP_NETHERITE, 6.0f, 0.2f, REPAIR, ARMOR_ASSET);
}
