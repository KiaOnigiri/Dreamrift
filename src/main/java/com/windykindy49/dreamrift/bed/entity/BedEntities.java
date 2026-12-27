package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.draw.FriendEntity;
import com.windykindy49.dreamrift.bed.draw.PictureEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Whoever and whatever moves in the chapter. */
public final class BedEntities {
    public static final EntityType<UnderlightEntity> UNDERLIGHT = add("bed_underlight", still(UnderlightEntity::new, 1.6F, 0.4F, 48));
    public static final EntityType<ChildEntity> CHILD = add("bed_child", FabricEntityTypeBuilder.<ChildEntity>create(SpawnGroup.MISC, ChildEntity::new).dimensions(EntityDimensions.fixed(1.0F, 1.0F)).trackRangeChunks(20).trackedUpdateRate(20).fireImmune());
    public static final EntityType<FigureEntity> FIGURE = add("bed_figure", still(FigureEntity::new, 0.6F, 0.8F, 64));
    public static final EntityType<FoundEntity> FOUND = add("bed_found", still(FoundEntity::new, 0.8F, 0.3F, 48));
    public static final EntityType<BundleEntity> BUNDLE = add("bed_bundle", still(BundleEntity::new, 0.75F, 0.6F, 64));
    public static final EntityType<PictureEntity> PICTURE = add("bed_picture", still(PictureEntity::new, 2.0F, 2.0F, 96));

    public static final EntityType<YoyoEntity> YOYO = add("bed_yoyo", FabricEntityTypeBuilder.<YoyoEntity>create(SpawnGroup.MISC, YoyoEntity::new).dimensions(EntityDimensions.fixed(0.4F, 0.4F)).trackRangeBlocks(48).trackedUpdateRate(1));
    public static final EntityType<ShotEntity> SHOT = add("bed_shot", FabricEntityTypeBuilder.<ShotEntity>create(SpawnGroup.MISC, ShotEntity::new).dimensions(EntityDimensions.fixed(0.2F, 0.2F)).trackRangeBlocks(64).trackedUpdateRate(4));
    public static final EntityType<TopEntity> TOP = add("bed_top", FabricEntityTypeBuilder.<TopEntity>create(SpawnGroup.MISC, TopEntity::new).dimensions(EntityDimensions.fixed(0.7F, 0.8F)).trackRangeBlocks(64).trackedUpdateRate(2));
    public static final EntityType<CarEntity> CAR = add("bed_car", FabricEntityTypeBuilder.<CarEntity>create(SpawnGroup.MISC, CarEntity::new).dimensions(EntityDimensions.fixed(1.9F, 1.35F)).trackRangeBlocks(96).trackedUpdateRate(2));
    public static final EntityType<PlaneEntity> PLANE = add("bed_paper_plane", FabricEntityTypeBuilder.<PlaneEntity>create(SpawnGroup.MISC, PlaneEntity::new).dimensions(EntityDimensions.fixed(1.2F, 0.5F)).trackRangeBlocks(128).trackedUpdateRate(2));
    public static final EntityType<TrainEntity> TRAIN = add("bed_train", FabricEntityTypeBuilder.<TrainEntity>create(SpawnGroup.MISC, TrainEntity::new).dimensions(EntityDimensions.fixed(2.4F, 2.0F)).trackRangeBlocks(200).trackedUpdateRate(20).fireImmune());

    public static final EntityType<DustEntity> DUST = add("bed_dust_bunny", FabricEntityTypeBuilder.<DustEntity>create(SpawnGroup.MONSTER, DustEntity::new).dimensions(EntityDimensions.changing(0.8F, 0.75F)).trackRangeBlocks(96));
    public static final EntityType<SockEntity> SOCK = add("bed_sock_snake", FabricEntityTypeBuilder.<SockEntity>create(SpawnGroup.MONSTER, SockEntity::new).dimensions(EntityDimensions.changing(1.1F, 1.2F)).trackRangeBlocks(96).trackedUpdateRate(2));
    public static final EntityType<BrokenEntity> BROKEN = add("bed_broken_soldier", FabricEntityTypeBuilder.<BrokenEntity>create(SpawnGroup.MONSTER, BrokenEntity::new).dimensions(EntityDimensions.changing(0.9F, 2.5F)).trackRangeBlocks(96));
    public static final EntityType<BranchEntity> BRANCH = add("bed_branch_shadow", FabricEntityTypeBuilder.<BranchEntity>create(SpawnGroup.MONSTER, BranchEntity::new).dimensions(EntityDimensions.changing(1.0F, 1.0F)).trackRangeBlocks(200).trackedUpdateRate(2).fireImmune());
    public static final EntityType<SoldierEntity> SOLDIER = add("bed_tin_soldier", FabricEntityTypeBuilder.<SoldierEntity>create(SpawnGroup.MISC, SoldierEntity::new).dimensions(EntityDimensions.changing(0.8F, 2.5F)).trackRangeBlocks(96));
    public static final EntityType<CaptainEntity> CAPTAIN = add("bed_tin_captain", FabricEntityTypeBuilder.<CaptainEntity>create(SpawnGroup.MISC, CaptainEntity::new).dimensions(EntityDimensions.fixed(0.9F, 2.8F)).trackRangeBlocks(96).fireImmune());
    public static final EntityType<BearEntity> BEAR = add("bed_bear", FabricEntityTypeBuilder.<BearEntity>create(SpawnGroup.MISC, BearEntity::new).dimensions(EntityDimensions.fixed(1.7F, 2.9F)).trackRangeBlocks(96));
    public static final EntityType<FriendEntity> FRIEND = add("bed_drawn_friend", FabricEntityTypeBuilder.<FriendEntity>create(SpawnGroup.MISC, FriendEntity::new).dimensions(EntityDimensions.fixed(0.8F, 1.7F)).trackRangeBlocks(96));

    // those of the later nights
    public static final EntityType<DollEntity> DOLL = add("bed_doll", FabricEntityTypeBuilder.<DollEntity>create(SpawnGroup.MONSTER, DollEntity::new).dimensions(EntityDimensions.changing(0.9F, 2.7F)).trackRangeBlocks(96));
    public static final EntityType<SeamstressEntity> SEAMSTRESS = add("bed_seamstress", FabricEntityTypeBuilder.<SeamstressEntity>create(SpawnGroup.MISC, SeamstressEntity::new).dimensions(EntityDimensions.fixed(0.8F, 2.5F)).trackRangeBlocks(96).fireImmune());

    public static final EntityType<MothEntity> MOTH = add("bed_moth", FabricEntityTypeBuilder.<MothEntity>create(SpawnGroup.MONSTER, MothEntity::new).dimensions(EntityDimensions.changing(1.1F, 0.95F)).trackRangeBlocks(96).trackedUpdateRate(2));
    public static final EntityType<HamsterEntity> HAMSTER = add("bed_hamster", FabricEntityTypeBuilder.<HamsterEntity>create(SpawnGroup.MISC, HamsterEntity::new).dimensions(EntityDimensions.fixed(1.5F, 1.7F)).trackRangeBlocks(96));
    public static final EntityType<HookEntity> HOOK = add("bed_hook", FabricEntityTypeBuilder.<HookEntity>create(SpawnGroup.MISC, HookEntity::new).dimensions(EntityDimensions.fixed(0.3F, 0.3F)).trackRangeBlocks(96).trackedUpdateRate(1));

    public static final EntityType<SitterEntity> SITTER = add("bed_sitter", FabricEntityTypeBuilder.<SitterEntity>create(SpawnGroup.MONSTER, SitterEntity::new).dimensions(EntityDimensions.changing(3.2F, 15.5F)).trackRangeBlocks(240).trackedUpdateRate(2).fireImmune());
    public static final EntityType<HandEntity> HAND = add("bed_hand", FabricEntityTypeBuilder.<HandEntity>create(SpawnGroup.MONSTER, HandEntity::new).dimensions(EntityDimensions.changing(2.2F, 1.1F)).trackRangeBlocks(160).trackedUpdateRate(1).fireImmune());

    public static final EntityType<BogeyEntity> BOGEY = add("bed_bogey", FabricEntityTypeBuilder.<BogeyEntity>create(SpawnGroup.MISC, BogeyEntity::new).dimensions(EntityDimensions.changing(6.0F, 12.0F)).trackRangeBlocks(320).trackedUpdateRate(1).fireImmune());

    // those of other children's rooms, and of the books
    public static final EntityType<WayEntity> WAY = add("bed_way", still(WayEntity::new, 1.0F, 13.0F, 128));
    public static final EntityType<GadgetEntity> GADGET = add("bed_gadget", FabricEntityTypeBuilder.<GadgetEntity>create(SpawnGroup.MISC, GadgetEntity::new).dimensions(EntityDimensions.changing(2.8F, 0.9F)).trackRangeBlocks(200).trackedUpdateRate(3).fireImmune());
    public static final EntityType<HostEntity> HOST = add("bed_host", FabricEntityTypeBuilder.<HostEntity>create(SpawnGroup.MISC, HostEntity::new).dimensions(EntityDimensions.fixed(2.2F, 3.6F)).trackRangeBlocks(200).fireImmune());
    public static final EntityType<DreadEntity> DREAD = add("bed_dread", FabricEntityTypeBuilder.<DreadEntity>create(SpawnGroup.MISC, DreadEntity::new).dimensions(EntityDimensions.changing(6.0F, 12.0F)).trackRangeBlocks(240).trackedUpdateRate(1).fireImmune());
    public static final EntityType<FloatEntity> FLOAT = add("bed_float", FabricEntityTypeBuilder.<FloatEntity>create(SpawnGroup.MISC, FloatEntity::new).dimensions(EntityDimensions.fixed(4.2F, 1.2F)).trackRangeBlocks(200).trackedUpdateRate(2).fireImmune());
    public static final EntityType<PaperEntity> PAPER = add("bed_paper_folk", FabricEntityTypeBuilder.<PaperEntity>create(SpawnGroup.MISC, PaperEntity::new).dimensions(EntityDimensions.changing(3.0F, 5.0F)).trackRangeBlocks(200).trackedUpdateRate(1).fireImmune());
    public static final EntityType<StickerEntity> STICKER = add("bed_sticker", FabricEntityTypeBuilder.<StickerEntity>create(SpawnGroup.MISC, StickerEntity::new).dimensions(EntityDimensions.fixed(0.5F, 0.5F)).trackRangeBlocks(64).trackedUpdateRate(40));
    public static final EntityType<ShipEntity> SHIP = add("bed_ship", FabricEntityTypeBuilder.<ShipEntity>create(SpawnGroup.MISC, ShipEntity::new).dimensions(EntityDimensions.fixed(1.6F, 0.7F)).trackRangeBlocks(128).trackedUpdateRate(3));
    public static final EntityType<PloughEntity> PLOUGH = add("bed_plough", FabricEntityTypeBuilder.<PloughEntity>create(SpawnGroup.MISC, PloughEntity::new).dimensions(EntityDimensions.fixed(0.9F, 0.9F)).trackRangeBlocks(96).trackedUpdateRate(2));

    private BedEntities() {
    }

    private static <T extends Entity> FabricEntityTypeBuilder<T> still(EntityType.EntityFactory<T> make, float wide, float high, int seen) {
        return FabricEntityTypeBuilder.create(SpawnGroup.MISC, make).dimensions(EntityDimensions.fixed(wide, high)).trackRangeBlocks(seen).trackedUpdateRate(20);
    }

    private static <T extends Entity> EntityType<T> add(String name, FabricEntityTypeBuilder<T> builder) {
        return Registry.register(Registries.ENTITY_TYPE, Dreamrift.id(name), builder.build());
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(DUST, DustEntity.attributes());
        FabricDefaultAttributeRegistry.register(SOCK, SockEntity.attributes());
        FabricDefaultAttributeRegistry.register(BROKEN, BrokenEntity.attributes());
        FabricDefaultAttributeRegistry.register(BRANCH, BranchEntity.attributes());
        FabricDefaultAttributeRegistry.register(SOLDIER, SoldierEntity.attributes());
        FabricDefaultAttributeRegistry.register(CAPTAIN, CaptainEntity.attributes());
        FabricDefaultAttributeRegistry.register(BEAR, BearEntity.attributes());
        FabricDefaultAttributeRegistry.register(FRIEND, FriendEntity.attributes());
        FabricDefaultAttributeRegistry.register(DOLL, DollEntity.attributes());
        FabricDefaultAttributeRegistry.register(SEAMSTRESS, SeamstressEntity.attributes());
        FabricDefaultAttributeRegistry.register(MOTH, MothEntity.attributes());
        FabricDefaultAttributeRegistry.register(HAMSTER, HamsterEntity.attributes());
        FabricDefaultAttributeRegistry.register(SITTER, SitterEntity.attributes());
        FabricDefaultAttributeRegistry.register(HAND, HandEntity.attributes());
        FabricDefaultAttributeRegistry.register(BOGEY, BogeyEntity.attributes());
        FabricDefaultAttributeRegistry.register(HOST, HostEntity.attributes());
    }
}
