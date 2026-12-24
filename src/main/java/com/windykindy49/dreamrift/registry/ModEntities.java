package com.windykindy49.dreamrift.registry;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.DrowserEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.entity.SleepySandEntity;
import com.windykindy49.dreamrift.entity.SleepyDartEntity;
import com.windykindy49.dreamrift.entity.NightmareEntity;
import com.windykindy49.dreamrift.entity.NightmarePropEntity;
import com.windykindy49.dreamrift.entity.SleepwalkerEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

public final class ModEntities {
    public static final EntityType<SleepingBodyEntity> SLEEPING_BODY = add("sleeping_body",
        FabricEntityTypeBuilder.<SleepingBodyEntity>create(SpawnGroup.MISC, SleepingBodyEntity::new).dimensions(EntityDimensions.fixed(0.9F, 0.45F)).trackRangeBlocks(64).trackedUpdateRate(10));
    public static final EntityType<DreamMoteEntity> DREAM_MOTE = add("dream_mote",
        FabricEntityTypeBuilder.<DreamMoteEntity>create(SpawnGroup.MISC, DreamMoteEntity::new).dimensions(EntityDimensions.fixed(0.6F, 0.6F)).trackRangeBlocks(48).trackedUpdateRate(20));
    public static final EntityType<com.windykindy49.dreamrift.entity.SwingEntity> WONDER_SWING = add("wonder_swing",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.SwingEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.SwingEntity::new).dimensions(EntityDimensions.fixed(1.1F, 0.6F))
            .trackRangeBlocks(80).trackedUpdateRate(20));
    public static final EntityType<ShadeEntity> SHADE = add("shade",
        FabricEntityTypeBuilder.<ShadeEntity>create(SpawnGroup.MONSTER, ShadeEntity::new).dimensions(EntityDimensions.fixed(0.7F, 2.1F)).trackRangeBlocks(64));
    public static final EntityType<DreamMothEntity> DREAM_MOTH = add("dream_moth",
        FabricEntityTypeBuilder.<DreamMothEntity>create(SpawnGroup.AMBIENT, DreamMothEntity::new).dimensions(EntityDimensions.fixed(0.45F, 0.3F)).trackRangeBlocks(48));
    public static final EntityType<DrowserEntity> DROWSER = add("drowser",
        FabricEntityTypeBuilder.<DrowserEntity>create(SpawnGroup.CREATURE, DrowserEntity::new).dimensions(EntityDimensions.fixed(0.8F, 1.0F)).trackRangeBlocks(48));
    public static final EntityType<SleeplessEntity> SLEEPLESS = add("sleepless",
        FabricEntityTypeBuilder.<SleeplessEntity>create(SpawnGroup.MONSTER, SleeplessEntity::new).dimensions(EntityDimensions.fixed(0.6F, 2.2F)).trackRangeBlocks(64));
    public static final EntityType<SleepySandEntity> SLEEPY_SAND = add("sleepy_sand",
        FabricEntityTypeBuilder.<SleepySandEntity>create(SpawnGroup.MISC, SleepySandEntity::new).dimensions(EntityDimensions.fixed(0.25F, 0.25F)).trackRangeBlocks(48).trackedUpdateRate(10));

    public static final EntityType<SleepyDartEntity> SLEEPY_DART = add("sleepy_dart",
        FabricEntityTypeBuilder.<SleepyDartEntity>create(SpawnGroup.MISC, SleepyDartEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).trackRangeBlocks(64).trackedUpdateRate(20));

    public static final EntityType<NightmareEntity> NIGHTMARE = add("nightmare",
        FabricEntityTypeBuilder.<NightmareEntity>create(SpawnGroup.MONSTER, NightmareEntity::new).dimensions(EntityDimensions.fixed(0.8F, 2.9F)).trackRangeBlocks(96).fireImmune());
    public static final EntityType<NightmarePropEntity> NIGHTMARE_PROP = add("nightmare_prop",
        FabricEntityTypeBuilder.<NightmarePropEntity>create(SpawnGroup.MISC, NightmarePropEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).trackRangeBlocks(96).trackedUpdateRate(2));

    public static final EntityType<SleepwalkerEntity> SLEEPWALKER = add("sleepwalker",
        FabricEntityTypeBuilder.<SleepwalkerEntity>create(SpawnGroup.MONSTER, SleepwalkerEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.95F)).trackRangeBlocks(64));

    public static final EntityType<com.windykindy49.dreamrift.entity.SandmanEntity> SANDMAN = add("sandman",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.SandmanEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.SandmanEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.7F)).trackRangeBlocks(64));
    public static final EntityType<com.windykindy49.dreamrift.entity.CryptGuardEntity> CRYPT_GUARD = add("crypt_guard",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.CryptGuardEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.CryptGuardEntity::new).dimensions(EntityDimensions.fixed(0.7F, 2.1F)).trackRangeBlocks(64).fireImmune());
    public static final EntityType<com.windykindy49.dreamrift.entity.NightTerrorEntity> NIGHT_TERROR = add("night_terror",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.NightTerrorEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.NightTerrorEntity::new).dimensions(EntityDimensions.fixed(1.2F, 3.4F)).trackRangeBlocks(96).fireImmune());
    public static final EntityType<com.windykindy49.dreamrift.entity.TerrorShadowEntity> TERROR_SHADOW = add("terror_shadow",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.TerrorShadowEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.TerrorShadowEntity::new).dimensions(EntityDimensions.fixed(0.9F, 2.9F)).trackRangeBlocks(96).fireImmune());

    public static final EntityType<com.windykindy49.dreamrift.entity.RiftEntity> RIFT = add("rift",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.RiftEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.RiftEntity::new).dimensions(EntityDimensions.fixed(1.0F, 2.6F)).trackRangeBlocks(128).trackedUpdateRate(20).fireImmune());

    public static final EntityType<com.windykindy49.dreamrift.entity.DreamFireflyEntity> DREAM_FIREFLY = add("dream_firefly",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.DreamFireflyEntity>create(SpawnGroup.AMBIENT, com.windykindy49.dreamrift.entity.DreamFireflyEntity::new).dimensions(EntityDimensions.fixed(0.3F, 0.3F))
            .trackRangeBlocks(64));
    public static final EntityType<com.windykindy49.dreamrift.entity.PasserbyEntity> PASSERBY = add("passerby",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.PasserbyEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.PasserbyEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.9F))
            .trackRangeBlocks(80));
    public static final EntityType<com.windykindy49.dreamrift.entity.WanderingNightmareEntity> WANDERING_NIGHTMARE = add("wandering_nightmare",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.WanderingNightmareEntity>create(SpawnGroup.MONSTER, com.windykindy49.dreamrift.entity.WanderingNightmareEntity::new)
            .dimensions(EntityDimensions.fixed(1.1F, 1.3F)).trackRangeBlocks(96).fireImmune());
    public static final EntityType<com.windykindy49.dreamrift.entity.LostDreamEntity> LOST_DREAM = add("lost_dream",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.LostDreamEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.LostDreamEntity::new).dimensions(EntityDimensions.fixed(0.8F, 1.2F))
            .trackRangeBlocks(96));
    public static final EntityType<com.windykindy49.dreamrift.entity.SkyWhaleEntity> SKY_WHALE = add("sky_whale",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.SkyWhaleEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.SkyWhaleEntity::new)
            .dimensions(EntityDimensions.fixed(com.windykindy49.dreamrift.entity.SkyWhaleEntity.WIDTH, com.windykindy49.dreamrift.entity.SkyWhaleEntity.HEIGHT)).trackRangeBlocks(240).trackedUpdateRate(2));

    public static final EntityType<com.windykindy49.dreamrift.entity.MemoryShardEntity> MEMORY_SHARD = add("memory_shard",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.MemoryShardEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.MemoryShardEntity::new).dimensions(EntityDimensions.fixed(0.6F, 0.8F))
            .trackRangeBlocks(96).trackedUpdateRate(20));
    public static final EntityType<com.windykindy49.dreamrift.entity.EchoEntity> ECHO = add("echo",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.EchoEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.EchoEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.8F))
            .trackRangeBlocks(64).trackedUpdateRate(5));
    public static final EntityType<com.windykindy49.dreamrift.entity.RagGuardianEntity> RAG_GUARDIAN = add("rag_guardian",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.RagGuardianEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.RagGuardianEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.9F))
            .trackRangeBlocks(64));

    public static final EntityType<com.windykindy49.dreamrift.entity.FirstDreamerEntity> FIRST_DREAMER = add("first_dreamer",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.FirstDreamerEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.FirstDreamerEntity::new).dimensions(EntityDimensions.fixed(0.7F, 1.25F))
            .trackRangeBlocks(64).trackedUpdateRate(40));
    public static final EntityType<com.windykindy49.dreamrift.entity.UninvitedEntity> UNINVITED = add("uninvited",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.UninvitedEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.UninvitedEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.8F))
            .trackRangeBlocks(96).trackedUpdateRate(2));
    public static final EntityType<com.windykindy49.dreamrift.entity.FigureEntity> FIGURE = add("figure",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.FigureEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.FigureEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.8F))
            .trackRangeBlocks(64).trackedUpdateRate(4));
    public static final EntityType<com.windykindy49.dreamrift.entity.WovenGuardianEntity> WOVEN_GUARDIAN = add("woven_guardian",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.WovenGuardianEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.WovenGuardianEntity::new).dimensions(EntityDimensions.fixed(0.65F, 2.0F))
            .trackRangeBlocks(64).trackedUpdateRate(3));
    public static final EntityType<com.windykindy49.dreamrift.entity.DreamEaterEntity> DREAM_EATER = add("dream_eater",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.DreamEaterEntity>create(SpawnGroup.MONSTER, com.windykindy49.dreamrift.entity.DreamEaterEntity::new).dimensions(EntityDimensions.fixed(3.4F, 3.6F))
            .trackRangeBlocks(128).trackedUpdateRate(2).fireImmune());
    public static final EntityType<com.windykindy49.dreamrift.entity.DoubleEntity> DOUBLE = add("double",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.DoubleEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.DoubleEntity::new).dimensions(EntityDimensions.fixed(0.6F, 1.8F))
            .trackRangeBlocks(96).trackedUpdateRate(2));
    public static final EntityType<com.windykindy49.dreamrift.entity.CompanionEntity> COMPANION = add("companion",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.CompanionEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.CompanionEntity::new).dimensions(EntityDimensions.changing(0.5F, 0.5F))
            .trackRangeBlocks(64).trackedUpdateRate(2));
    public static final EntityType<com.windykindy49.dreamrift.entity.ChalkMarkEntity> CHALK_MARK = add("chalk_mark",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.ChalkMarkEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.ChalkMarkEntity::new).dimensions(EntityDimensions.fixed(0.9F, 0.06F))
            .trackRangeBlocks(64).trackedUpdateRate(40));
    public static final EntityType<com.windykindy49.dreamrift.entity.DreamBobberEntity> DREAM_BOBBER = add("dream_bobber",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.DreamBobberEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.DreamBobberEntity::new).dimensions(EntityDimensions.fixed(0.3F, 0.3F))
            .trackRangeBlocks(64).trackedUpdateRate(10));
    public static final EntityType<com.windykindy49.dreamrift.entity.BottleEntity> BOTTLE = add("bottle",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.BottleEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.BottleEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F))
            .trackRangeBlocks(64).trackedUpdateRate(10));
    public static final EntityType<com.windykindy49.dreamrift.entity.RaftEntity> RAFT = add("raft",
        FabricEntityTypeBuilder.<com.windykindy49.dreamrift.entity.RaftEntity>create(SpawnGroup.MISC, com.windykindy49.dreamrift.entity.RaftEntity::new).dimensions(EntityDimensions.fixed(1.5F, 0.4F))
            .trackRangeBlocks(96).trackedUpdateRate(3));

    private ModEntities() {
    }

    private static <T extends Entity> EntityType<T> add(String name, FabricEntityTypeBuilder<T> builder) {
        return Registry.register(Registries.ENTITY_TYPE, Dreamrift.id(name), builder.build());
    }

    public static void init() {
        ModParticles.init();
        FabricDefaultAttributeRegistry.register(SHADE, ShadeEntity.attributes());
        FabricDefaultAttributeRegistry.register(DREAM_MOTH, DreamMothEntity.attributes());
        FabricDefaultAttributeRegistry.register(DROWSER, DrowserEntity.attributes());
        FabricDefaultAttributeRegistry.register(SLEEPLESS, SleeplessEntity.attributes());
        FabricDefaultAttributeRegistry.register(NIGHTMARE, NightmareEntity.attributes());
        FabricDefaultAttributeRegistry.register(SLEEPWALKER, SleepwalkerEntity.attributes());
        FabricDefaultAttributeRegistry.register(SANDMAN, com.windykindy49.dreamrift.entity.SandmanEntity.attributes());
        FabricDefaultAttributeRegistry.register(CRYPT_GUARD, com.windykindy49.dreamrift.entity.CryptGuardEntity.attributes());
        FabricDefaultAttributeRegistry.register(NIGHT_TERROR, com.windykindy49.dreamrift.entity.NightTerrorEntity.attributes());
        FabricDefaultAttributeRegistry.register(TERROR_SHADOW, com.windykindy49.dreamrift.entity.TerrorShadowEntity.attributes());
        FabricDefaultAttributeRegistry.register(DREAM_FIREFLY, com.windykindy49.dreamrift.entity.DreamFireflyEntity.attributes());
        FabricDefaultAttributeRegistry.register(PASSERBY, com.windykindy49.dreamrift.entity.PasserbyEntity.attributes());
        FabricDefaultAttributeRegistry.register(WANDERING_NIGHTMARE, com.windykindy49.dreamrift.entity.WanderingNightmareEntity.attributes());
        FabricDefaultAttributeRegistry.register(LOST_DREAM, com.windykindy49.dreamrift.entity.LostDreamEntity.attributes());
        FabricDefaultAttributeRegistry.register(RAG_GUARDIAN, com.windykindy49.dreamrift.entity.RagGuardianEntity.attributes());
        FabricDefaultAttributeRegistry.register(UNINVITED, com.windykindy49.dreamrift.entity.UninvitedEntity.attributes());
        FabricDefaultAttributeRegistry.register(FIGURE, com.windykindy49.dreamrift.entity.FigureEntity.attributes());
        FabricDefaultAttributeRegistry.register(DOUBLE, com.windykindy49.dreamrift.entity.FigureEntity.attributes());
        FabricDefaultAttributeRegistry.register(WOVEN_GUARDIAN, com.windykindy49.dreamrift.entity.WovenGuardianEntity.attributes());
        FabricDefaultAttributeRegistry.register(DREAM_EATER, com.windykindy49.dreamrift.entity.DreamEaterEntity.attributes());
        SpawnRestriction.register(SLEEPLESS, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, SleeplessEntity::canSpawn);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.DARK_FOREST, BiomeKeys.SWAMP, BiomeKeys.MANGROVE_SWAMP), SpawnGroup.MONSTER, SLEEPLESS, 60, 1, 2);
    }
}
