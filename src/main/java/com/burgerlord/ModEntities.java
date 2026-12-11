package com.burgerlord;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BurgerLordMod.MODID);

    public static final RegistryObject<EntityType<BurgerLordEntity>> BURGER_LORD = ENTITIES.register("burger_lord",
            () -> EntityType.Builder.of(BurgerLordEntity::new, MobCategory.MONSTER)
                    .sized(1.0f, 2.6f)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "burger_lord"))));

    public static final RegistryObject<EntityType<BurgerMinionEntity>> BURGER_MINION = ENTITIES.register("burger_minion",
            () -> EntityType.Builder.of(BurgerMinionEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.6f)
                    .fireImmune()
                    .clientTrackingRange(8)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "burger_minion"))));

    public static final RegistryObject<EntityType<CourierEntity>> COURIER = ENTITIES.register("courier",
            () -> EntityType.Builder.of(CourierEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.9f)
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "courier"))));

    public static final RegistryObject<EntityType<TaxiEntity>> TAXI = ENTITIES.register("taxi",
            () -> EntityType.Builder.of(TaxiEntity::new, MobCategory.MISC)
                    .sized(1.8f, 1.7f)
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(BurgerLordMod.MODID, "taxi"))));
}
