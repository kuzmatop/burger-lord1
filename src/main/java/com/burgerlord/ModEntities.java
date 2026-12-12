/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.Identifier
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package com.burgerlord;

import com.burgerlord.BurgerLordEntity;
import com.burgerlord.BurgerMinionEntity;
import com.burgerlord.CourierEntity;
import com.burgerlord.TaxiEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"burgerlord");
    public static final RegistryObject<EntityType<BurgerLordEntity>> BURGER_LORD = ENTITIES.register("burger_lord", () -> EntityType.Builder.of(BurgerLordEntity::new, (MobCategory)MobCategory.MONSTER).sized(1.0f, 2.6f).fireImmune().clientTrackingRange(10).build(ResourceKey.create((ResourceKey)Registries.ENTITY_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)"burgerlord", (String)"burger_lord"))));
    public static final RegistryObject<EntityType<BurgerMinionEntity>> BURGER_MINION = ENTITIES.register("burger_minion", () -> EntityType.Builder.of(BurgerMinionEntity::new, (MobCategory)MobCategory.MONSTER).sized(0.6f, 1.6f).fireImmune().clientTrackingRange(8).build(ResourceKey.create((ResourceKey)Registries.ENTITY_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)"burgerlord", (String)"burger_minion"))));
    public static final RegistryObject<EntityType<CourierEntity>> COURIER = ENTITIES.register("courier", () -> EntityType.Builder.of(CourierEntity::new, (MobCategory)MobCategory.MISC).sized(0.6f, 1.9f).clientTrackingRange(10).build(ResourceKey.create((ResourceKey)Registries.ENTITY_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)"burgerlord", (String)"courier"))));
    public static final RegistryObject<EntityType<TaxiEntity>> TAXI = ENTITIES.register("taxi", () -> EntityType.Builder.of(TaxiEntity::new, (MobCategory)MobCategory.MISC).sized(1.8f, 1.7f).clientTrackingRange(10).build(ResourceKey.create((ResourceKey)Registries.ENTITY_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)"burgerlord", (String)"taxi"))));
    public static final RegistryObject<EntityType<ArtemCloneEntity>> ARTEM_CLONE = ENTITIES.register("artem_clone", () -> EntityType.Builder.of(ArtemCloneEntity::new, (MobCategory)MobCategory.MISC).sized(0.6f, 1.95f).clientTrackingRange(10).build(ResourceKey.create((ResourceKey)Registries.ENTITY_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)"burgerlord", (String)"artem_clone"))));
}

