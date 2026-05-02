package com.frommod.frommod.init;

import com.frommod.frommod.FROMmod;
import com.frommod.frommod.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntityTypes {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, FROMmod.MOD_ID);

    public static final RegistryObject<EntityType<CreatureEntity>> CREATURE =
            ENTITY_TYPES.register("creature",
                    () -> EntityType.Builder.<CreatureEntity>of(CreatureEntity::new, MobCategory.MONSTER)
                            .sized(0.8F, 2.1F)
                            .clientTrackingRange(8)
                            .build(new ResourceLocation(FROMmod.MOD_ID, "creature").toString()));

    public static final RegistryObject<EntityType<WatcherEntity>> WATCHER =
            ENTITY_TYPES.register("watcher",
                    () -> EntityType.Builder.<WatcherEntity>of(WatcherEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .clientTrackingRange(10)
                            .build(new ResourceLocation(FROMmod.MOD_ID, "watcher").toString()));

    public static final RegistryObject<EntityType<WraithEntity>> WRAITH =
            ENTITY_TYPES.register("wraith",
                    () -> EntityType.Builder.<WraithEntity>of(WraithEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.9F)
                            .clientTrackingRange(8)
                            .build(new ResourceLocation(FROMmod.MOD_ID, "wraith").toString()));

    public static final RegistryObject<EntityType<AbominationEntity>> ABOMINATION =
            ENTITY_TYPES.register("abomination",
                    () -> EntityType.Builder.<AbominationEntity>of(AbominationEntity::new, MobCategory.MONSTER)
                            .sized(2.0F, 3.5F)
                            .clientTrackingRange(12)
                            .build(new ResourceLocation(FROMmod.MOD_ID, "abomination").toString()));

    public static final RegistryObject<EntityType<MimicEntity>> MIMIC =
            ENTITY_TYPES.register("mimic",
                    () -> EntityType.Builder.<MimicEntity>of(MimicEntity::new, MobCategory.MONSTER)
                            .sized(0.7F, 1.95F)
                            .clientTrackingRange(8)
                            .build(new ResourceLocation(FROMmod.MOD_ID, "mimic").toString()));

    public static final RegistryObject<EntityType<SurvivorNPCEntity>> SURVIVOR_NPC =
            ENTITY_TYPES.register("survivor_npc",
                    () -> EntityType.Builder.<SurvivorNPCEntity>of(SurvivorNPCEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.95F)
                            .clientTrackingRange(8)
                            .build(new ResourceLocation(FROMmod.MOD_ID, "survivor_npc").toString()));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
